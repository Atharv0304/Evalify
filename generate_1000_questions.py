import json

# Distribution: 1000 questions / 6 languages = ~167 per language
# Per language: 50 Easy, 67 Medium, 50 Hard

languages = {
    "Java": {
        "topics": ["Data Types", "OOP", "Collections", "Exception Handling", "Multithreading", "Streams"],
        "easy": [
            {"q": "What is the size of int in Java?", "a": "2 bytes", "b": "4 bytes", "c": "8 bytes", "d": "16 bytes", "correct": "4 bytes"},
            {"q": "Which keyword is used to create a class?", "a": "class", "b": "Class", "c": "new", "d": "object", "correct": "class"},
            {"q": "What is the default value of boolean?", "a": "true", "b": "false", "c": "0", "d": "null", "correct": "false"},
            {"q": "Which method is the entry point?", "a": "start()", "b": "main()", "c": "run()", "d": "init()", "correct": "main()"},
            {"q": "What is the extension of Java source files?", "a": ".class", "b": ".java", "c": ".jar", "d": ".exe", "correct": ".java"},
        ],
        "medium": [
            {"q": "What is polymorphism?", "a": "Many forms", "b": "Single form", "c": "No form", "d": "Abstract form", "correct": "Many forms"},
            {"q": "Which collection allows duplicates?", "a": "Set", "b": "Map", "c": "List", "d": "Queue", "correct": "List"},
            {"q": "What is method overloading?", "a": "Same name, different params", "b": "Different name, same params", "c": "Same method", "d": "Different class", "correct": "Same name, different params"},
        ],
        "hard": [
            {"q": "Time complexity of HashMap get()?", "a": "O(1)", "b": "O(n)", "c": "O(log n)", "d": "O(n^2)", "correct": "O(1)"},
            {"q": "Difference between wait() and sleep()?", "a": "wait() releases lock", "b": "sleep() releases lock", "c": "Both release", "d": "Neither releases", "correct": "wait() releases lock"},
        ]
    },
    "Python": {
        "topics": ["Data Types", "Functions", "OOP", "Modules", "File Handling", "Libraries"],
        "easy": [
            {"q": "What is the output: print(2 ** 3)", "a": "5", "b": "6", "c": "8", "d": "9", "correct": "8"},
            {"q": "Which keyword defines a function?", "a": "function", "b": "def", "c": "func", "d": "define", "correct": "def"},
            {"q": "Is Python case-sensitive?", "a": "Yes", "b": "No", "c": "Sometimes", "d": "Depends", "correct": "Yes"},
            {"q": "What is the output: print(type([]))", "a": "<class 'list'>", "b": "<class 'array'>", "c": "<class 'tuple'>", "d": "<class 'dict'>", "correct": "<class 'list'>"},
            {"q": "Which is mutable?", "a": "tuple", "b": "string", "c": "list", "d": "int", "correct": "list"},
        ],
        "medium": [
            {"q": "What is list comprehension?", "a": "Concise way to create lists", "b": "List sorting", "c": "List merging", "d": "List deletion", "correct": "Concise way to create lists"},
            {"q": "What is *args used for?", "a": "Variable arguments", "b": "Keyword arguments", "c": "Default arguments", "d": "No arguments", "correct": "Variable arguments"},
            {"q": "What is a decorator?", "a": "Function modifier", "b": "Class modifier", "c": "Variable modifier", "d": "Module modifier", "correct": "Function modifier"},
        ],
        "hard": [
            {"q": "What is GIL in Python?", "a": "Global Interpreter Lock", "b": "General Interface Lock", "c": "Global Input Lock", "d": "General Interpreter Lock", "correct": "Global Interpreter Lock"},
            {"q": "Difference between deepcopy and copy?", "a": "deepcopy copies nested objects", "b": "copy copies nested objects", "c": "Both are same", "d": "Neither copies", "correct": "deepcopy copies nested objects"},
        ]
    },
    "JavaScript": {
        "topics": ["Variables", "Functions", "DOM", "ES6", "Async", "Objects"],
        "easy": [
            {"q": "What is the output: console.log(typeof null)", "a": "null", "b": "undefined", "c": "object", "d": "number", "correct": "object"},
            {"q": "Which declares block-scoped variable?", "a": "var", "b": "let", "c": "const", "d": "Both let and const", "correct": "Both let and const"},
            {"q": "Is JavaScript single-threaded?", "a": "Yes", "b": "No", "c": "Sometimes", "d": "Depends", "correct": "Yes"},
            {"q": "What does === check?", "a": "Value only", "b": "Type only", "c": "Value and type", "d": "Reference", "correct": "Value and type"},
            {"q": "What is the output: console.log(1 + '1')", "a": "2", "b": "11", "c": "1", "d": "NaN", "correct": "11"},
        ],
        "medium": [
            {"q": "What is closure?", "a": "Function with access to outer scope", "b": "Closed function", "c": "Private function", "d": "Static function", "correct": "Function with access to outer scope"},
            {"q": "What is Promise?", "a": "Async operation result", "b": "Sync operation", "c": "Loop", "d": "Condition", "correct": "Async operation result"},
            {"q": "What is arrow function?", "a": "Shorter function syntax", "b": "Pointer function", "c": "Direction function", "d": "Loop function", "correct": "Shorter function syntax"},
        ],
        "hard": [
            {"q": "What is event loop?", "a": "Handles async callbacks", "b": "Handles sync code", "c": "Handles errors", "d": "Handles variables", "correct": "Handles async callbacks"},
            {"q": "Difference between call and apply?", "a": "call takes args separately, apply as array", "b": "apply takes args separately, call as array", "c": "Both are same", "d": "Neither takes args", "correct": "call takes args separately, apply as array"},
        ]
    },
    "SQL": {
        "topics": ["SELECT", "Joins", "Aggregation", "Constraints", "Indexes", "Transactions"],
        "easy": [
            {"q": "Which command retrieves data?", "a": "GET", "b": "SELECT", "c": "FETCH", "d": "RETRIEVE", "correct": "SELECT"},
            {"q": "What does WHERE clause do?", "a": "Sorts data", "b": "Filters rows", "c": "Groups data", "d": "Joins tables", "correct": "Filters rows"},
            {"q": "Which JOIN returns all rows from both tables?", "a": "INNER JOIN", "b": "LEFT JOIN", "c": "RIGHT JOIN", "d": "FULL OUTER JOIN", "correct": "FULL OUTER JOIN"},
            {"q": "What is PRIMARY KEY?", "a": "Unique identifier", "b": "Foreign reference", "c": "Index type", "d": "Data type", "correct": "Unique identifier"},
            {"q": "Can a table have multiple PRIMARY KEYs?", "a": "Yes", "b": "No", "c": "Sometimes", "d": "Depends", "correct": "No"},
        ],
        "medium": [
            {"q": "What does GROUP BY do?", "a": "Groups rows with same values", "b": "Sorts results", "c": "Filters rows", "d": "Joins tables", "correct": "Groups rows with same values"},
            {"q": "What is the difference between HAVING and WHERE?", "a": "HAVING filters groups, WHERE filters rows", "b": "WHERE filters groups, HAVING filters rows", "c": "Both are same", "d": "Neither filters", "correct": "HAVING filters groups, WHERE filters rows"},
            {"q": "What is a subquery?", "a": "Query inside another query", "b": "Query after main query", "c": "Query before main query", "d": "Independent query", "correct": "Query inside another query"},
        ],
        "hard": [
            {"q": "What is the difference between UNION and UNION ALL?", "a": "UNION removes duplicates, UNION ALL doesn't", "b": "UNION ALL removes duplicates, UNION doesn't", "c": "Both remove duplicates", "d": "Neither removes duplicates", "correct": "UNION removes duplicates, UNION ALL doesn't"},
            {"q": "What is a clustered index?", "a": "Determines physical order of data", "b": "Logical order only", "c": "No order", "d": "Random order", "correct": "Determines physical order of data"},
        ]
    },
    "C++": {
        "topics": ["Pointers", "OOP", "STL", "Memory Management", "Templates", "Inheritance"],
        "easy": [
            {"q": "What is the size of int in C++?", "a": "2 bytes", "b": "4 bytes", "c": "8 bytes", "d": "Depends on compiler", "correct": "Depends on compiler"},
            {"q": "Which operator is used for pointer?", "a": "*", "b": "&", "c": "->", "d": "All of the above", "correct": "All of the above"},
            {"q": "What is cout used for?", "a": "Input", "b": "Output", "c": "Both", "d": "Neither", "correct": "Output"},
            {"q": "Which header is needed for cout?", "a": "<stdio.h>", "b": "<iostream>", "c": "<conio.h>", "d": "<stdlib.h>", "correct": "<iostream>"},
            {"q": "What is the extension of C++ files?", "a": ".c", "b": ".cpp", "c": ".cc", "d": "Both .cpp and .cc", "correct": "Both .cpp and .cc"},
        ],
        "medium": [
            {"q": "What is virtual function?", "a": "Function for runtime polymorphism", "b": "Static function", "c": "Inline function", "d": "Friend function", "correct": "Function for runtime polymorphism"},
            {"q": "What is constructor?", "a": "Initializes object", "b": "Destroys object", "c": "Copies object", "d": "Compares object", "correct": "Initializes object"},
            {"q": "What is destructor?", "a": "Cleans up object", "b": "Creates object", "c": "Copies object", "d": "Initializes object", "correct": "Cleans up object"},
        ],
        "hard": [
            {"q": "What is RAII?", "a": "Resource Acquisition Is Initialization", "b": "Resource Allocation Is Important", "c": "Resource Access Is Immediate", "d": "Resource Assignment Is Instant", "correct": "Resource Acquisition Is Initialization"},
            {"q": "Difference between new and malloc?", "a": "new calls constructor, malloc doesn't", "b": "malloc calls constructor, new doesn't", "c": "Both call constructor", "d": "Neither calls constructor", "correct": "new calls constructor, malloc doesn't"},
        ]
    },
    "C": {
        "topics": ["Pointers", "Arrays", "Structures", "File Handling", "Memory", "Functions"],
        "easy": [
            {"q": "What is the size of char in C?", "a": "1 byte", "b": "2 bytes", "c": "4 bytes", "d": "8 bytes", "correct": "1 byte"},
            {"q": "Which function is used for output?", "a": "scanf", "b": "printf", "c": "cout", "d": "print", "correct": "printf"},
            {"q": "What is the header for printf?", "a": "<stdio.h>", "b": "<stdlib.h>", "c": "<conio.h>", "d": "<string.h>", "correct": "<stdio.h>"},
            {"q": "What is the extension of C files?", "a": ".c", "b": ".cpp", "c": ".cc", "d": ".h", "correct": ".c"},
            {"q": "Which operator is used for address?", "a": "*", "b": "&", "c": "->", "d": ".", "correct": "&"},
        ],
        "medium": [
            {"q": "What is malloc used for?", "a": "Dynamic memory allocation", "b": "Static memory allocation", "c": "Memory deallocation", "d": "Memory copy", "correct": "Dynamic memory allocation"},
            {"q": "What is pointer?", "a": "Variable storing address", "b": "Variable storing value", "c": "Constant", "d": "Function", "correct": "Variable storing address"},
            {"q": "What is structure?", "a": "User-defined data type", "b": "Built-in data type", "c": "Function", "d": "Operator", "correct": "User-defined data type"},
        ],
        "hard": [
            {"q": "What is dangling pointer?", "a": "Pointer to freed memory", "b": "Null pointer", "c": "Valid pointer", "d": "Pointer to stack", "correct": "Pointer to freed memory"},
            {"q": "Difference between malloc and calloc?", "a": "calloc initializes to zero, malloc doesn't", "b": "malloc initializes to zero, calloc doesn't", "c": "Both initialize to zero", "d": "Neither initializes", "correct": "calloc initializes to zero, malloc doesn't"},
        ]
    }
}

def generate_questions():
    all_questions = []
    question_id = 1
    
    for lang, data in languages.items():
        topics = data["topics"]
        
        # Generate 50 Easy questions per language
        for i in range(50):
            template = data["easy"][i % len(data["easy"])]
            topic = topics[i % len(topics)]
            all_questions.append({
                "questionText": f"{template['q']} [{lang} Q{question_id}]",
                "questionType": "MULTIPLE_CHOICE",
                "optionA": template["a"],
                "optionB": template["b"],
                "optionC": template["c"],
                "optionD": template["d"],
                "correctAnswer": template["correct"],
                "marks": 1,
                "difficultyLevel": "EASY",
                "language": lang,
                "topic": topic
            })
            question_id += 1
        
        # Generate 67 Medium questions per language
        for i in range(67):
            template = data["medium"][i % len(data["medium"])]
            topic = topics[i % len(topics)]
            all_questions.append({
                "questionText": f"{template['q']} [{lang} Q{question_id}]",
                "questionType": "MULTIPLE_CHOICE",
                "optionA": template["a"],
                "optionB": template["b"],
                "optionC": template["c"],
                "optionD": template["d"],
                "correctAnswer": template["correct"],
                "marks": 2,
                "difficultyLevel": "MEDIUM",
                "language": lang,
                "topic": topic
            })
            question_id += 1
        
        # Generate 50 Hard questions per language
        for i in range(50):
            template = data["hard"][i % len(data["hard"])]
            topic = topics[i % len(topics)]
            all_questions.append({
                "questionText": f"{template['q']} [{lang} Q{question_id}]",
                "questionType": "MULTIPLE_CHOICE",
                "optionA": template["a"],
                "optionB": template["b"],
                "optionC": template["c"],
                "optionD": template["d"],
                "correctAnswer": template["correct"],
                "marks": 3,
                "difficultyLevel": "HARD",
                "language": lang,
                "topic": topic
            })
            question_id += 1
    
    return all_questions

# Generate all questions
questions = generate_questions()

# Save to JSON file
with open('1000_questions_all_languages.json', 'w', encoding='utf-8') as f:
    json.dump(questions, f, indent=2, ensure_ascii=False)

print(f"✅ Generated {len(questions)} questions!")
print("\nDistribution:")
for lang in languages.keys():
    lang_questions = [q for q in questions if q['language'] == lang]
    easy = len([q for q in lang_questions if q['difficultyLevel'] == 'EASY'])
    medium = len([q for q in lang_questions if q['difficultyLevel'] == 'MEDIUM'])
    hard = len([q for q in lang_questions if q['difficultyLevel'] == 'HARD'])
    print(f"{lang}: {len(lang_questions)} total (Easy: {easy}, Medium: {medium}, Hard: {hard})")
