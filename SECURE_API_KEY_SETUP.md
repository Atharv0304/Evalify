# SECURE API KEY CONFIGURATION

## ⚠️ NEVER commit API keys to Git!

## Method 1: Environment Variable (RECOMMENDED)

### Windows (Command Prompt)
```cmd
set OPENAI_API_KEY=your-new-key-here
mvn spring-boot:run
```

### Windows (PowerShell)
```powershell
$env:OPENAI_API_KEY="your-new-key-here"
mvn spring-boot:run
```

### Linux/Mac
```bash
export OPENAI_API_KEY=your-new-key-here
mvn spring-boot:run
```

## Method 2: Create .env file (NOT tracked by Git)

1. Create file: `.env` in project root
2. Add to `.gitignore`:
```
.env
*.env
```

3. Add to `.env`:
```
OPENAI_API_KEY=your-new-key-here
```

4. Load in application:
```properties
openai.api.key=${OPENAI_API_KEY}
```

## Method 3: IDE Configuration

### IntelliJ IDEA
1. Run → Edit Configurations
2. Environment Variables: `OPENAI_API_KEY=your-key`
3. Apply → Run

### Eclipse
1. Run → Run Configurations
2. Environment tab
3. Add: `OPENAI_API_KEY=your-key`

## Method 4: System Environment Variable (Permanent)

### Windows
1. Search "Environment Variables"
2. System Properties → Environment Variables
3. New → Variable: `OPENAI_API_KEY`, Value: `your-key`
4. Restart IDE/Terminal

### Linux/Mac
Add to `~/.bashrc` or `~/.zshrc`:
```bash
export OPENAI_API_KEY="your-key"
```

## IMPORTANT SECURITY STEPS

1. ✅ Revoke exposed key: https://platform.openai.com/api-keys
2. ✅ Generate new key
3. ✅ Add `.env` to `.gitignore`
4. ✅ Never commit keys to Git
5. ✅ Use environment variables
6. ✅ Rotate keys regularly

## Current Configuration

The application reads from environment variable:
```properties
openai.api.key=${OPENAI_API_KEY:your-api-key-here}
```

If `OPENAI_API_KEY` not set, uses fallback questions (no AI).

## Test Configuration

```bash
# Set key
set OPENAI_API_KEY=sk-your-new-key

# Start server
mvn spring-boot:run

# Test in browser console
fetch('/api/practice/generate', {
  method: 'POST',
  headers: {
    'Authorization': 'Bearer ' + localStorage.getItem('token'),
    'Content-Type': 'application/json'
  },
  body: JSON.stringify({
    language: 'Java',
    topic: 'OOP',
    difficulty: 'EASY',
    questionCount: 5
  })
}).then(r => r.json()).then(console.log);
```

## Fallback Mode

If API key not configured, system uses built-in questions:
- 5 quality questions per language
- Covers Java, Python, JavaScript, SQL, C++, C
- No API costs
- Instant response

## Cost Monitoring

- Check usage: https://platform.openai.com/usage
- Set spending limits
- Monitor API calls
- ~$0.003 per 10-question test
