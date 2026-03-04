package com.exam.online.service.impl;

import com.exam.online.dto.AIGeneratedQuestionDTO;
import com.exam.online.service.AIQuestionGeneratorService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.*;

@Service
public class OpenAIQuestionGeneratorService implements AIQuestionGeneratorService {

    @Value("${openai.api.key:}")
    private String apiKey;

    @Value("${openai.api.url:https://api.openai.com/v1/chat/completions}")
    private String apiUrl;

    @Value("${openai.model:gpt-3.5-turbo}")
    private String model;

    private final RestTemplate restTemplate = new RestTemplate();
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public List<AIGeneratedQuestionDTO> generateQuestions(String language, String topic, String difficulty, int count) {
        try {
            String prompt = buildPrompt(language, topic, difficulty, count);
            String response = callOpenAI(prompt);
            return parseResponse(response, count);
        } catch (Exception e) {
            System.err.println("AI generation failed: " + e.getMessage());
            return generateFallbackQuestions(language, topic, difficulty, count);
        }
    }

    private String buildPrompt(String language, String topic, String difficulty, int count) {
        return String.format(
            "Generate EXACTLY %d COMPLETELY UNIQUE AND DIFFERENT %s difficulty multiple-choice questions about %s in %s programming language. " +
            "IMPORTANT: Each question MUST be distinct - no repetition or similar questions. " +
            "Return ONLY a JSON array with this exact structure (no markdown, no explanation): " +
            "[{\"questionText\":\"question\",\"optionA\":\"option A\",\"optionB\":\"option B\"," +
            "\"optionC\":\"option C\",\"optionD\":\"option D\",\"correctAnswer\":\"correct option text\"," +
            "\"marks\":%d,\"explanation\":\"brief explanation\"}]. " +
            "Make questions practical, non-generic, and test real understanding. " +
            "Ensure correctAnswer matches exactly one of the options.",
            count, difficulty, topic, language, getDifficultyMarks(difficulty)
        );
    }

    private String callOpenAI(String prompt) throws Exception {
        if (apiKey == null || apiKey.isEmpty() || apiKey.equals("your-api-key-here")) {
            System.out.println("OpenAI API key not configured, using fallback questions");
            throw new RuntimeException("OpenAI API key not configured");
        }

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(apiKey);

        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("model", model);
        requestBody.put("messages", List.of(
            Map.of("role", "system", "content", "You are an expert programming instructor creating exam questions."),
            Map.of("role", "user", "content", prompt)
        ));
        requestBody.put("temperature", 0.8);
        requestBody.put("max_tokens", 2000);

        HttpEntity<Map<String, Object>> request = new HttpEntity<>(requestBody, headers);
        ResponseEntity<String> response = restTemplate.exchange(apiUrl, HttpMethod.POST, request, String.class);

        JsonNode root = objectMapper.readTree(response.getBody());
        return root.path("choices").get(0).path("message").path("content").asText();
    }

    private List<AIGeneratedQuestionDTO> parseResponse(String response, int expectedCount) {
        try {
            // Remove markdown code blocks if present
            String cleaned = response.replaceAll("```json\\s*", "").replaceAll("```\\s*", "").trim();
            
            JsonNode questionsNode = objectMapper.readTree(cleaned);
            List<AIGeneratedQuestionDTO> questions = new ArrayList<>();

            if (questionsNode.isArray()) {
                for (JsonNode node : questionsNode) {
                    AIGeneratedQuestionDTO question = AIGeneratedQuestionDTO.builder()
                        .questionText(node.path("questionText").asText())
                        .optionA(node.path("optionA").asText())
                        .optionB(node.path("optionB").asText())
                        .optionC(node.path("optionC").asText())
                        .optionD(node.path("optionD").asText())
                        .correctAnswer(node.path("correctAnswer").asText())
                        .marks(node.path("marks").asInt(1))
                        .explanation(node.path("explanation").asText(""))
                        .build();

                    if (validateQuestion(question)) {
                        questions.add(question);
                    }
                }
            }

            return questions.isEmpty() ? generateFallbackQuestions("Java", "Basics", "EASY", expectedCount) : questions;
        } catch (Exception e) {
            System.err.println("Failed to parse AI response: " + e.getMessage());
            return generateFallbackQuestions("Java", "Basics", "EASY", expectedCount);
        }
    }

    @Override
    public boolean validateQuestion(AIGeneratedQuestionDTO question) {
        if (question.getQuestionText() == null || question.getQuestionText().trim().isEmpty()) return false;
        if (question.getOptionA() == null || question.getOptionB() == null) return false;
        if (question.getOptionC() == null || question.getOptionD() == null) return false;
        if (question.getCorrectAnswer() == null) return false;

        // Verify correct answer matches one of the options
        String correct = question.getCorrectAnswer().trim();
        return correct.equals(question.getOptionA()) || correct.equals(question.getOptionB()) ||
               correct.equals(question.getOptionC()) || correct.equals(question.getOptionD());
    }

    private List<AIGeneratedQuestionDTO> generateFallbackQuestions(String language, String topic, String difficulty, int count) {
        List<AIGeneratedQuestionDTO> questions = new ArrayList<>();
        int marks = getDifficultyMarks(difficulty);

        Map<String, String[][]> questionTemplates = new HashMap<>();
        questionTemplates.put("Java", new String[][]{
            {"What is the size of int in Java?", "2 bytes", "4 bytes", "8 bytes", "16 bytes", "4 bytes"},
            {"Which keyword is used for inheritance?", "extends", "implements", "inherits", "super", "extends"},
            {"What is the default value of boolean?", "true", "false", "0", "null", "false"},
            {"Which method is the entry point?", "start()", "main()", "run()", "init()", "main()"},
            {"What is polymorphism?", "Many forms", "Single form", "No form", "Abstract form", "Many forms"},
            {"Which is not a primitive type?", "int", "String", "boolean", "char", "String"},
            {"What does JVM stand for?", "Java Virtual Machine", "Java Variable Method", "Java Version Manager", "Java Visual Mode", "Java Virtual Machine"},
            {"Which package is imported by default?", "java.util", "java.io", "java.lang", "java.net", "java.lang"},
            {"What is encapsulation?", "Data hiding", "Data showing", "Data copying", "Data deleting", "Data hiding"},
            {"Which keyword prevents inheritance?", "static", "final", "private", "protected", "final"},
            {"What is an interface?", "Abstract contract", "Concrete class", "Data type", "Variable", "Abstract contract"},
            {"Which loop checks condition first?", "do-while", "while", "for-each", "Both while and for", "Both while and for"},
            {"What is ArrayList?", "Dynamic array", "Fixed array", "Linked list", "Hash table", "Dynamic array"},
            {"Which keyword creates object?", "create", "new", "make", "object", "new"},
            {"What is exception handling?", "Error management", "Error creation", "Error ignoring", "Error logging", "Error management"},
            {"Which is thread-safe?", "ArrayList", "Vector", "LinkedList", "HashSet", "Vector"},
            {"What is abstraction?", "Hiding complexity", "Showing details", "Data storage", "Memory allocation", "Hiding complexity"},
            {"Which keyword for constant?", "const", "final", "static", "immutable", "final"},
            {"What is HashMap?", "Key-value storage", "Array", "List", "Set", "Key-value storage"},
            {"Which is checked exception?", "IOException", "NullPointerException", "ArrayIndexOutOfBoundsException", "ArithmeticException", "IOException"},
            {"What is method overloading?", "Same name different parameters", "Different name same parameters", "Same signature", "Different return type", "Same name different parameters"},
            {"Which keyword for subclass?", "extends", "implements", "inherits", "derives", "extends"},
            {"What is static method?", "Class level method", "Instance method", "Abstract method", "Final method", "Class level method"},
            {"Which is immutable?", "String", "StringBuilder", "StringBuffer", "ArrayList", "String"},
            {"What is garbage collection?", "Automatic memory management", "Manual cleanup", "Data deletion", "Variable removal", "Automatic memory management"},
            {"Which keyword for interface implementation?", "extends", "implements", "inherits", "uses", "implements"},
            {"What is constructor chaining?", "Calling one constructor from another", "Multiple constructors", "Constructor overloading", "Inheritance", "Calling one constructor from another"},
            {"Which is wrapper class?", "Integer", "int", "number", "digit", "Integer"},
            {"What is serialization?", "Object to byte stream", "Byte to object", "Data encryption", "Data compression", "Object to byte stream"},
            {"Which keyword prevents method override?", "static", "final", "private", "abstract", "final"},
            {"What is lambda expression?", "Anonymous function", "Named function", "Class method", "Static method", "Anonymous function"},
            {"Which collection allows duplicates?", "List", "Set", "Map", "None", "List"},
            {"What is multithreading?", "Concurrent execution", "Sequential execution", "Single execution", "Parallel processing", "Concurrent execution"},
            {"Which is functional interface?", "Runnable", "Serializable", "Cloneable", "Comparable", "Runnable"},
            {"What is method overriding?", "Redefining parent method", "Multiple methods same name", "Static method", "Final method", "Redefining parent method"},
            {"Which keyword for package?", "package", "import", "module", "namespace", "package"},
            {"What is try-catch?", "Exception handling", "Loop control", "Condition check", "Method call", "Exception handling"},
            {"Which is access modifier?", "public", "static", "final", "abstract", "public"},
            {"What is this keyword?", "Current object reference", "Parent reference", "Class reference", "Method reference", "Current object reference"},
            {"Which is marker interface?", "Serializable", "Runnable", "Comparable", "Iterable", "Serializable"},
            {"What is super keyword?", "Parent class reference", "Current class reference", "Child class reference", "Static reference", "Parent class reference"},
            {"Which is primitive type?", "int", "Integer", "String", "Object", "int"},
            {"What is break statement?", "Exit loop", "Skip iteration", "Continue loop", "Start loop", "Exit loop"},
            {"Which is logical operator?", "&&", "+", "=", ".", "&&"},
            {"What is continue statement?", "Skip current iteration", "Exit loop", "Start loop", "End program", "Skip current iteration"}
        });
        questionTemplates.put("Python", new String[][]{
            {"What is the output: print(2 ** 3)", "5", "6", "8", "9", "8"},
            {"Which keyword defines a function?", "function", "def", "func", "define", "def"},
            {"Is Python case-sensitive?", "Yes", "No", "Sometimes", "Depends", "Yes"},
            {"Which is mutable?", "tuple", "string", "list", "int", "list"},
            {"What is list comprehension?", "Concise list creation", "List sorting", "List merging", "List deletion", "Concise list creation"},
            {"What does len() return?", "Length of object", "Type of object", "Value of object", "Name of object", "Length of object"},
            {"Which is used for comments?", "//", "#", "/**/", "--", "#"},
            {"What is lambda?", "Anonymous function", "Named function", "Class method", "Variable", "Anonymous function"},
            {"Which imports all from module?", "import *", "from module import *", "import all", "from all", "from module import *"},
            {"What is dictionary?", "Key-value pairs", "Ordered list", "Set of values", "Single value", "Key-value pairs"},
            {"Which loop iterates over sequence?", "while", "for", "do-while", "repeat", "for"},
            {"What is self in class?", "Instance reference", "Class reference", "Module reference", "Function reference", "Instance reference"},
            {"Which creates empty list?", "list()", "[]", "Both", "None", "Both"},
            {"What is pip?", "Package installer", "Python interpreter", "IDE", "Compiler", "Package installer"},
            {"Which is immutable?", "list", "dict", "tuple", "set", "tuple"},
            {"What is range()?", "Sequence of numbers", "Random number", "String range", "List range", "Sequence of numbers"},
            {"Which is string method?", "upper()", "add()", "push()", "insert()", "upper()"},
            {"What is None?", "Null value", "Zero", "Empty string", "False", "Null value"},
            {"Which is comparison operator?", "==", "=", ":=", "===", "=="},
            {"What is try-except?", "Exception handling", "Loop control", "Function definition", "Class creation", "Exception handling"},
            {"Which is logical operator?", "and", "&", "&&", "AND", "and"},
            {"What is __init__?", "Constructor", "Destructor", "Method", "Variable", "Constructor"},
            {"Which is file mode for reading?", "r", "w", "a", "x", "r"},
            {"What is enumerate()?", "Index and value pairs", "Only index", "Only value", "Length", "Index and value pairs"},
            {"Which is set operation?", "union()", "merge()", "combine()", "join()", "union()"},
            {"What is map()?", "Apply function to iterable", "Create map", "Dictionary method", "List method", "Apply function to iterable"},
            {"Which is module for regex?", "re", "regex", "pattern", "match", "re"},
            {"What is filter()?", "Filter elements", "Sort elements", "Map elements", "Reduce elements", "Filter elements"},
            {"Which is inheritance keyword?", "class Child(Parent)", "class Child extends Parent", "class Child inherits Parent", "class Child from Parent", "class Child(Parent)"},
            {"What is zip()?", "Combine iterables", "Compress data", "Extract data", "Sort data", "Combine iterables"},
            {"Which is string formatting?", "f-string", "s-string", "t-string", "r-string", "f-string"},
            {"What is with statement?", "Context manager", "Loop", "Condition", "Function", "Context manager"},
            {"Which is list method?", "append()", "add()", "push()", "insert_end()", "append()"},
            {"What is *args?", "Variable arguments", "Pointer", "Multiplication", "Power", "Variable arguments"},
            {"Which is dict method?", "keys()", "indices()", "elements()", "items_only()", "keys()"},
            {"What is **kwargs?", "Keyword arguments", "Power operator", "Pointer", "Multiplication", "Keyword arguments"},
            {"Which is boolean value?", "True", "true", "TRUE", "yes", "True"},
            {"What is slice?", "Substring/sublist", "Split", "Join", "Merge", "Substring/sublist"},
            {"Which is type conversion?", "int()", "integer()", "toInt()", "asInt()", "int()"},
            {"What is generator?", "Lazy iterator", "List creator", "Function type", "Class type", "Lazy iterator"},
            {"Which is membership operator?", "in", "contains", "has", "exists", "in"},
            {"What is decorator?", "Function modifier", "Class modifier", "Variable modifier", "Module modifier", "Function modifier"},
            {"Which is identity operator?", "is", "==", "===", "equals", "is"},
            {"What is pass statement?", "Null operation", "Skip loop", "Exit function", "Continue loop", "Null operation"},
            {"Which is math function?", "abs()", "absolute()", "positive()", "magnitude()", "abs()"}
        });
        questionTemplates.put("JavaScript", new String[][]{
            {"What is the output: typeof null", "null", "undefined", "object", "number", "object"},
            {"Which declares block-scoped variable?", "var", "let", "const", "Both let and const", "Both let and const"},
            {"Is JavaScript single-threaded?", "Yes", "No", "Sometimes", "Depends", "Yes"},
            {"What does === check?", "Value only", "Type only", "Value and type", "Reference", "Value and type"},
            {"What is closure?", "Function with outer scope access", "Closed function", "Private function", "Static function", "Function with outer scope access"},
            {"Which is not a data type?", "undefined", "null", "float", "symbol", "float"},
            {"What is NaN?", "Not a Number", "Null and None", "New Array Number", "Negative Number", "Not a Number"},
            {"Which creates array?", "[]", "Array()", "new Array()", "All of the above", "All of the above"},
            {"What is callback?", "Function passed as argument", "Return value", "Variable", "Loop", "Function passed as argument"},
            {"Which is falsy value?", "0", "false", "empty string", "All of the above", "All of the above"},
            {"What is promise?", "Async operation result", "Variable", "Function", "Loop", "Async operation result"},
            {"Which method adds to array end?", "push()", "pop()", "shift()", "unshift()", "push()"},
            {"What is arrow function?", "Shorter function syntax", "Pointer function", "Direction function", "Loop function", "Shorter function syntax"},
            {"Which is hoisted?", "var", "let", "const", "All", "var"},
            {"What is JSON?", "Data format", "Programming language", "Framework", "Library", "Data format"},
            {"Which is array method?", "map()", "each()", "iterate()", "loop()", "map()"},
            {"What is async/await?", "Promise syntax sugar", "Loop type", "Variable type", "Function type", "Promise syntax sugar"},
            {"Which is string method?", "split()", "divide()", "separate()", "break()", "split()"},
            {"What is destructuring?", "Extract values from objects/arrays", "Destroy objects", "Delete variables", "Remove properties", "Extract values from objects/arrays"},
            {"Which is comparison operator?", "===", "=", ":=", "eq", "==="},
            {"What is spread operator?", "...", "***", ">>>", "<<<", "..."},
            {"Which is loop?", "for", "while", "do-while", "All of the above", "All of the above"},
            {"What is this keyword?", "Context reference", "Variable", "Function", "Class", "Context reference"},
            {"Which is object method?", "Object.keys()", "Object.get()", "Object.fetch()", "Object.retrieve()", "Object.keys()"},
            {"What is prototype?", "Object inheritance mechanism", "Data type", "Function type", "Variable type", "Object inheritance mechanism"},
            {"Which is event method?", "addEventListener()", "addEvent()", "attachEvent()", "bindEvent()", "addEventListener()"},
            {"What is DOM?", "Document Object Model", "Data Object Model", "Dynamic Object Model", "Document Operation Model", "Document Object Model"},
            {"Which is conditional operator?", "? :", "if", "switch", "case", "? :"},
            {"What is fetch()?", "HTTP request API", "Array method", "String method", "Math function", "HTTP request API"},
            {"Which is math method?", "Math.random()", "random()", "Math.rand()", "rand()", "Math.random()"},
            {"What is template literal?", "String with ${}", "Array literal", "Object literal", "Function literal", "String with ${}"},
            {"Which is array iteration?", "forEach()", "each()", "iterate()", "loop()", "forEach()"},
            {"What is class?", "Object blueprint", "Function type", "Variable type", "Data type", "Object blueprint"},
            {"Which is module system?", "ES6 modules", "CommonJS", "AMD", "All of the above", "All of the above"},
            {"What is constructor?", "Object initializer", "Function type", "Variable type", "Method type", "Object initializer"},
            {"Which is timing function?", "setTimeout()", "wait()", "delay()", "pause()", "setTimeout()"},
            {"What is event bubbling?", "Event propagation upward", "Event creation", "Event deletion", "Event stopping", "Event propagation upward"},
            {"Which is storage API?", "localStorage", "storage", "cache", "memory", "localStorage"},
            {"What is strict mode?", "Stricter parsing", "Loose parsing", "No parsing", "Fast parsing", "Stricter parsing"},
            {"Which is error type?", "TypeError", "Error", "Exception", "Fault", "TypeError"},
            {"What is generator?", "Function with yield", "Array generator", "Object generator", "String generator", "Function with yield"},
            {"Which is set method?", "add()", "push()", "insert()", "append()", "add()"},
            {"What is map?", "Key-value collection", "Array type", "Object type", "Function type", "Key-value collection"},
            {"Which is symbol?", "Unique identifier", "String type", "Number type", "Boolean type", "Unique identifier"}
        });
        questionTemplates.put("SQL", new String[][]{
            {"Which command retrieves data?", "GET", "SELECT", "FETCH", "RETRIEVE", "SELECT"},
            {"What does WHERE clause do?", "Sorts data", "Filters rows", "Groups data", "Joins tables", "Filters rows"},
            {"What is PRIMARY KEY?", "Unique identifier", "Foreign reference", "Index type", "Data type", "Unique identifier"},
            {"What does GROUP BY do?", "Groups rows with same values", "Sorts results", "Filters rows", "Joins tables", "Groups rows with same values"},
            {"Which JOIN returns all rows?", "INNER JOIN", "LEFT JOIN", "RIGHT JOIN", "FULL OUTER JOIN", "FULL OUTER JOIN"},
            {"What is FOREIGN KEY?", "References another table", "Unique value", "Primary identifier", "Index", "References another table"},
            {"Which sorts in descending order?", "ASC", "DESC", "SORT", "ORDER", "DESC"},
            {"What does COUNT() do?", "Counts rows", "Sums values", "Averages values", "Finds maximum", "Counts rows"},
            {"Which deletes all rows?", "DELETE", "TRUNCATE", "DROP", "Both DELETE and TRUNCATE", "Both DELETE and TRUNCATE"},
            {"What is INDEX?", "Speeds up queries", "Slows queries", "Stores data", "Deletes data", "Speeds up queries"},
            {"Which is aggregate function?", "SUM()", "SELECT", "WHERE", "FROM", "SUM()"},
            {"What does DISTINCT do?", "Removes duplicates", "Adds duplicates", "Sorts data", "Groups data", "Removes duplicates"},
            {"Which creates table?", "CREATE TABLE", "MAKE TABLE", "NEW TABLE", "ADD TABLE", "CREATE TABLE"},
            {"What is NULL?", "Absence of value", "Zero", "Empty string", "False", "Absence of value"},
            {"Which updates data?", "UPDATE", "MODIFY", "CHANGE", "ALTER", "UPDATE"},
            {"What is HAVING clause?", "Filter grouped data", "Filter rows", "Sort data", "Join tables", "Filter grouped data"},
            {"Which is string function?", "CONCAT()", "JOIN()", "MERGE()", "COMBINE()", "CONCAT()"},
            {"What is VIEW?", "Virtual table", "Physical table", "Index", "Constraint", "Virtual table"},
            {"Which is date function?", "NOW()", "TODAY()", "CURRENT()", "DATE()", "NOW()"},
            {"What is UNION?", "Combines result sets", "Joins tables", "Filters rows", "Groups data", "Combines result sets"},
            {"Which is constraint?", "NOT NULL", "FILTER", "SORT", "GROUP", "NOT NULL"},
            {"What is subquery?", "Query within query", "Multiple queries", "Joined query", "Sorted query", "Query within query"},
            {"Which is wildcard?", "%", "*", "?", "#", "%"},
            {"What is LIKE operator?", "Pattern matching", "Exact match", "Range match", "Null match", "Pattern matching"},
            {"Which is numeric function?", "AVG()", "AVERAGE()", "MEAN()", "MEDIAN()", "AVG()"},
            {"What is BETWEEN?", "Range operator", "Comparison operator", "Logical operator", "Arithmetic operator", "Range operator"},
            {"Which is logical operator?", "AND", "PLUS", "WITH", "ALSO", "AND"},
            {"What is IN operator?", "Multiple values check", "Range check", "Pattern check", "Null check", "Multiple values check"},
            {"Which is data type?", "VARCHAR", "STRING", "TEXT_TYPE", "CHAR_TYPE", "VARCHAR"},
            {"What is AUTO_INCREMENT?", "Automatic numbering", "Manual numbering", "Random numbering", "Fixed numbering", "Automatic numbering"},
            {"Which is transaction command?", "COMMIT", "SAVE", "STORE", "KEEP", "COMMIT"},
            {"What is ROLLBACK?", "Undo transaction", "Save transaction", "Start transaction", "End transaction", "Undo transaction"},
            {"Which is set operator?", "INTERSECT", "MERGE", "COMBINE", "MIX", "INTERSECT"},
            {"What is CASE statement?", "Conditional logic", "Loop logic", "Join logic", "Sort logic", "Conditional logic"},
            {"Which is join type?", "CROSS JOIN", "PARALLEL JOIN", "SERIES JOIN", "CHAIN JOIN", "CROSS JOIN"},
            {"What is LIMIT?", "Restrict rows returned", "Restrict columns", "Restrict tables", "Restrict databases", "Restrict rows returned"},
            {"Which is DDL command?", "ALTER", "SELECT", "INSERT", "UPDATE", "ALTER"},
            {"What is DML?", "Data Manipulation Language", "Data Management Language", "Data Modification Language", "Data Maintenance Language", "Data Manipulation Language"},
            {"Which is DCL command?", "GRANT", "SELECT", "INSERT", "CREATE", "GRANT"},
            {"What is normalization?", "Reduce redundancy", "Increase redundancy", "Delete data", "Copy data", "Reduce redundancy"},
            {"Which is 1NF rule?", "Atomic values", "No nulls", "Primary key", "Foreign key", "Atomic values"},
            {"What is stored procedure?", "Saved SQL code", "Temporary query", "View type", "Index type", "Saved SQL code"},
            {"Which is trigger event?", "INSERT", "SELECT", "SHOW", "DESCRIBE", "INSERT"},
            {"What is cursor?", "Result set pointer", "Table pointer", "Database pointer", "Column pointer", "Result set pointer"}
        });
        questionTemplates.put("C++", new String[][]{
            {"Which operator is used for pointer?", "*", "&", "->", "All of the above", "All of the above"},
            {"What is cout used for?", "Input", "Output", "Both", "Neither", "Output"},
            {"Which header is needed for cout?", "<stdio.h>", "<iostream>", "<conio.h>", "<stdlib.h>", "<iostream>"},
            {"What is virtual function?", "Runtime polymorphism", "Static function", "Inline function", "Friend function", "Runtime polymorphism"},
            {"What is constructor?", "Initializes object", "Destroys object", "Copies object", "Compares object", "Initializes object"},
            {"Which is access specifier?", "public", "private", "protected", "All of the above", "All of the above"},
            {"What is destructor?", "Cleans up object", "Creates object", "Copies object", "Modifies object", "Cleans up object"},
            {"Which is STL container?", "vector", "array", "list", "All of the above", "All of the above"},
            {"What is namespace?", "Scope for identifiers", "Data type", "Function", "Variable", "Scope for identifiers"},
            {"Which is loop?", "for", "while", "do-while", "All of the above", "All of the above"},
            {"What is reference?", "Alias for variable", "Pointer", "Value", "Function", "Alias for variable"},
            {"Which allocates memory?", "new", "malloc", "Both", "Neither", "Both"},
            {"What is inline function?", "Expanded at call site", "Virtual function", "Static function", "Friend function", "Expanded at call site"},
            {"Which is inheritance type?", "Single", "Multiple", "Multilevel", "All of the above", "All of the above"},
            {"What is template?", "Generic programming", "Class type", "Function type", "Variable type", "Generic programming"},
            {"Which is exception handling?", "try-catch", "if-else", "switch-case", "for-loop", "try-catch"},
            {"What is friend function?", "Access private members", "Public function", "Static function", "Virtual function", "Access private members"},
            {"Which is operator overloading?", "Redefine operators", "Create operators", "Delete operators", "Copy operators", "Redefine operators"},
            {"What is polymorphism?", "Many forms", "Single form", "No form", "Fixed form", "Many forms"},
            {"Which is pure virtual function?", "= 0", "= NULL", "= void", "= empty", "= 0"},
            {"What is abstract class?", "Has pure virtual function", "No virtual function", "All concrete", "No functions", "Has pure virtual function"},
            {"Which is copy constructor?", "Class(const Class&)", "Class(Class)", "Class(Class*)", "Class(&Class)", "Class(const Class&)"},
            {"What is this pointer?", "Current object", "Parent object", "Child object", "Static object", "Current object"},
            {"Which is static member?", "Shared by all objects", "Unique per object", "No sharing", "Dynamic member", "Shared by all objects"},
            {"What is const function?", "Cannot modify members", "Can modify members", "Static function", "Virtual function", "Cannot modify members"},
            {"Which is STL algorithm?", "sort()", "order()", "arrange()", "organize()", "sort()"},
            {"What is iterator?", "Container traversal", "Loop type", "Function type", "Variable type", "Container traversal"},
            {"Which is smart pointer?", "unique_ptr", "smart_ptr", "auto_ptr", "safe_ptr", "unique_ptr"},
            {"What is RAII?", "Resource Acquisition Is Initialization", "Random Access", "Runtime Analysis", "Resource Allocation", "Resource Acquisition Is Initialization"},
            {"Which is casting operator?", "static_cast", "cast", "convert", "change", "static_cast"},
            {"What is lambda?", "Anonymous function", "Named function", "Class method", "Static function", "Anonymous function"},
            {"Which is move semantics?", "std::move", "std::copy", "std::transfer", "std::shift", "std::move"},
            {"What is override keyword?", "Explicit override", "Implicit override", "No override", "Virtual override", "Explicit override"},
            {"Which is final keyword?", "Prevent override", "Allow override", "Force override", "Optional override", "Prevent override"},
            {"What is nullptr?", "Null pointer", "Zero", "Empty", "Void", "Null pointer"},
            {"Which is range-based loop?", "for(auto x : v)", "for(int i=0)", "while(x)", "do-while", "for(auto x : v)"},
            {"What is auto keyword?", "Type inference", "Automatic variable", "Static variable", "Const variable", "Type inference"},
            {"Which is constexpr?", "Compile-time constant", "Runtime constant", "Variable constant", "Dynamic constant", "Compile-time constant"},
            {"What is decltype?", "Deduce type", "Declare type", "Define type", "Delete type", "Deduce type"},
            {"Which is variadic template?", "Variable arguments", "Fixed arguments", "No arguments", "Single argument", "Variable arguments"},
            {"What is std::pair?", "Two values", "One value", "Three values", "Array", "Two values"},
            {"Which is associative container?", "map", "vector", "array", "deque", "map"},
            {"What is std::function?", "Function wrapper", "Function pointer", "Function type", "Function class", "Function wrapper"},
            {"Which is thread library?", "std::thread", "thread", "pthread", "mt", "std::thread"}
        });
        questionTemplates.put("C", new String[][]{
            {"What is the size of char?", "1 byte", "2 bytes", "4 bytes", "8 bytes", "1 byte"},
            {"Which function is used for output?", "scanf", "printf", "cout", "print", "printf"},
            {"What is malloc used for?", "Dynamic memory allocation", "Static allocation", "Memory deallocation", "Memory copy", "Dynamic memory allocation"},
            {"What is pointer?", "Variable storing address", "Variable storing value", "Constant", "Function", "Variable storing address"},
            {"What is structure?", "User-defined data type", "Built-in data type", "Function", "Operator", "User-defined data type"},
            {"Which header for printf?", "<stdio.h>", "<stdlib.h>", "<string.h>", "<math.h>", "<stdio.h>"},
            {"What does sizeof return?", "Size in bytes", "Size in bits", "Memory address", "Value", "Size in bytes"},
            {"Which is loop?", "for", "while", "do-while", "All of the above", "All of the above"},
            {"What is array?", "Collection of same type", "Collection of different types", "Single value", "Function", "Collection of same type"},
            {"Which frees memory?", "free()", "delete", "remove()", "clear()", "free()"},
            {"What is NULL?", "Null pointer", "Zero", "Empty string", "Undefined", "Null pointer"},
            {"Which is conditional?", "if", "switch", "Both", "Neither", "Both"},
            {"What is typedef?", "Creates type alias", "Defines variable", "Declares function", "Allocates memory", "Creates type alias"},
            {"Which is storage class?", "auto", "static", "extern", "All of the above", "All of the above"},
            {"What is recursion?", "Function calling itself", "Loop", "Condition", "Variable", "Function calling itself"},
            {"Which is string function?", "strlen()", "length()", "size()", "count()", "strlen()"},
            {"What is union?", "Shares memory", "Separate memory", "No memory", "Dynamic memory", "Shares memory"},
            {"Which is file operation?", "fopen()", "open()", "file_open()", "openfile()", "fopen()"},
            {"What is enum?", "Named integer constants", "String constants", "Float constants", "Char constants", "Named integer constants"},
            {"Which is bitwise operator?", "&", "&&", "and", "AND", "&"},
            {"What is macro?", "Preprocessor directive", "Function", "Variable", "Data type", "Preprocessor directive"},
            {"Which is format specifier?", "%d", "$d", "#d", "@d", "%d"},
            {"What is void pointer?", "Generic pointer", "Null pointer", "Integer pointer", "Char pointer", "Generic pointer"},
            {"Which is memory function?", "memcpy()", "copy()", "mem_copy()", "mcopy()", "memcpy()"},
            {"What is const?", "Constant value", "Variable value", "Dynamic value", "Random value", "Constant value"},
            {"Which is logical operator?", "||", "|", "or", "OR", "||"},
            {"What is static variable?", "Retains value", "Loses value", "No value", "Random value", "Retains value"},
            {"Which is increment operator?", "++", "+1", "inc", "add", "++"},
            {"What is pointer arithmetic?", "Add/subtract from pointer", "Multiply pointer", "Divide pointer", "Modulo pointer", "Add/subtract from pointer"},
            {"Which is comparison operator?", "==", "=", ":=", "eq", "=="},
            {"What is double pointer?", "Pointer to pointer", "Two pointers", "Double value", "Float pointer", "Pointer to pointer"},
            {"Which is ternary operator?", "? :", "if-else", "switch", "for", "? :"},
            {"What is extern?", "External linkage", "Internal linkage", "No linkage", "Static linkage", "External linkage"},
            {"Which is math function?", "sqrt()", "square_root()", "sqr()", "root()", "sqrt()"},
            {"What is register?", "Fast access storage", "Slow storage", "No storage", "Dynamic storage", "Fast access storage"},
            {"Which is string operation?", "strcpy()", "copy_str()", "str_copy()", "scopy()", "strcpy()"},
            {"What is volatile?", "Value can change", "Value constant", "Value static", "Value fixed", "Value can change"},
            {"Which is character function?", "isalpha()", "is_alpha()", "alpha()", "check_alpha()", "isalpha()"},
            {"What is break?", "Exit loop", "Skip iteration", "Continue loop", "Start loop", "Exit loop"},
            {"Which is assignment operator?", "=", "==", ":=", "<-", "="},
            {"What is continue?", "Skip iteration", "Exit loop", "Start loop", "End program", "Skip iteration"},
            {"Which is modulo operator?", "%", "mod", "//", "div", "%"},
            {"What is goto?", "Jump to label", "Loop control", "Function call", "Variable declaration", "Jump to label"},
            {"Which is sizeof operator?", "sizeof", "size", "length", "count", "sizeof"}
        });

        String[][] templates = questionTemplates.getOrDefault(language, questionTemplates.get("Java"));
        
        List<String[]> templateList = new ArrayList<>(Arrays.asList(templates));
        Collections.shuffle(templateList);
        
        int actualCount = Math.min(count, templateList.size());
        
        for (int i = 0; i < actualCount; i++) {
            String[] template = templateList.get(i);
            
            // Build question with correct answer as text
            AIGeneratedQuestionDTO question = AIGeneratedQuestionDTO.builder()
                .questionText(template[0])
                .optionA(template[1])
                .optionB(template[2])
                .optionC(template[3])
                .optionD(template[4])
                .correctAnswer(findCorrectAnswerLetter(template))
                .marks(marks)
                .explanation("This is a practice question. Configure OpenAI API key for more unique AI-generated questions.")
                .build();
            
            questions.add(question);
        }

        return questions;
    }
    
    private String findCorrectAnswerLetter(String[] template) {
        String correctText = template[5];
        if (correctText.equals(template[1])) return "A";
        if (correctText.equals(template[2])) return "B";
        if (correctText.equals(template[3])) return "C";
        if (correctText.equals(template[4])) return "D";
        return "A"; // Default fallback
    }

    private int getDifficultyMarks(String difficulty) {
        return switch (difficulty.toUpperCase()) {
            case "EASY" -> 1;
            case "MEDIUM" -> 2;
            case "HARD" -> 3;
            default -> 1;
        };
    }
}
