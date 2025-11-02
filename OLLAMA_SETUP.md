# 🤖 Ollama Configuration Guide for Windows

This guide covers setting up Ollama on Windows for the AI Code Analyzer project.

## 📋 Current Issue

You're seeing this error because the terminal session needs to be restarted after adding Ollama to PATH:
```
'ollama' is not recognized as an internal or external command,
operable program or batch file.
```

## 🛠️ Quick Fix

**Option 1: Restart Terminal (Recommended)**
1. Close your current terminal/command prompt
2. Open a new terminal session
3. Try `ollama --version`

**Option 2: Use Full Path (Temporary)**
```cmd
C:\Users\roris\AppData\Local\Programs\Ollama\ollama.exe --version
```

## 🔧 Complete Setup Steps

### 1. Verify Ollama Installation
```cmd
# Check if Ollama is installed
dir "C:\Users\roris\AppData\Local\Programs\Ollama"

# Should show:
# ollama.exe
# ollama app.exe
# lib/
```

### 2. Add to PATH (Already Done)
The PATH has been updated, but you need a new terminal session.

**To verify PATH is set correctly:**
```cmd
echo %PATH%
```
Look for: `C:\Users\roris\AppData\Local\Programs\Ollama`

### 3. Start Ollama Service
```cmd
# In a new terminal session:
ollama serve
```

**Expected output:**
```
Ollama is running on http://127.0.0.1:11434
```

### 4. Install Required Model
```cmd
# In another terminal (keep serve running):
ollama pull deepseek-r1:latest
```

### 5. Test Installation
```cmd
# Check available models
ollama list

# Test the model
ollama run deepseek-r1:latest "Hello, can you help me analyze code?"
```

## 🚀 Running with AI Code Analyzer

### Prerequisites Check
```cmd
# 1. Verify Java (Should be 17+)
java -version

# 2. Verify Maven is installed
mvn -version

# 3. Verify Ollama is accessible
ollama --version
```

### Start the Application
```cmd
# 1. Start Ollama service (in one terminal)
ollama serve

# 2. Navigate to project directory (in another terminal)
cd C:\Users\roris\Desktop\projects\ai-code-analyzer

# 3. Run the application
mvn spring-boot:run
```

### Application URLs
- **Web Interface**: http://localhost:8080
- **Admin Dashboard**: http://localhost:8080/admin
- **Health Check**: http://localhost:8080/actuator/health

## 🐛 Troubleshooting

### Issue 1: Command Not Found
**Problem**: `'ollama' is not recognized`
**Solution**: 
- Close and reopen terminal
- Or use full path: `C:\Users\roris\AppData\Local\Programs\Ollama\ollama.exe`

### Issue 2: Service Won't Start
**Problem**: `Error: listen tcp 127.0.0.1:11434: bind: address already in use`
**Solution**:
```cmd
# Check if already running
tasklist /FI "IMAGENAME eq ollama.exe"

# Kill existing process if needed
taskkill /F /IM ollama.exe
```

### Issue 3: Model Download Fails
**Problem**: Network or storage issues
**Solution**:
```cmd
# Check available space (DeepSeek R1 is ~5.2GB)
dir C:\Users\roris\.ollama\models

# Try alternative model if space is limited
ollama pull llama2:7b
```

### Issue 4: Application Can't Connect
**Problem**: `Warning: could not connect to a running Ollama instance`
**Solution**:
1. Ensure `ollama serve` is running
2. Check if port 11434 is available
3. Verify Windows Firewall isn't blocking

## ⚙️ Configuration for AI Code Analyzer

### Default Settings
The application expects Ollama at:
- **URL**: `http://localhost:11434`
- **Model**: `deepseek-r1:latest`
- **Timeout**: 300 seconds

### Custom Configuration
Edit `src/main/resources/application.yml`:
```yaml
ollama:
  base-url: http://localhost:11434
  model: deepseek-r1:latest
  timeout: 300
```

### Environment Variables
```cmd
# Set custom model
set OLLAMA_MODEL=llama2:7b

# Set custom URL
set OLLAMA_BASE_URL=http://localhost:11434
```

## 🔄 Starting Services in Order

### Manual Startup
```cmd
# Terminal 1: Start Ollama
ollama serve

# Terminal 2: Start Application
cd C:\Users\roris\Desktop\projects\ai-code-analyzer
mvn spring-boot:run
```

### Using Docker (Alternative)
```cmd
# Start everything with Docker Compose
docker-compose up -d
```

## 📊 Verification Commands

### Check Everything is Working
```cmd
# 1. Ollama service
curl http://localhost:11434/api/tags

# 2. Application health
curl http://localhost:8080/actuator/health

# 3. Model response
ollama run deepseek-r1:latest "Test response"
```

## 💡 Performance Tips

### For Better Performance
```cmd
# Set memory limits for Ollama
set OLLAMA_HOST=0.0.0.0:11434
set OLLAMA_KEEP_ALIVE=5m
set OLLAMA_NUM_PARALLEL=1
```

### For Large Projects
```yaml
# In application.yml
app:
  analysis:
    max-file-size: 52428800  # 50MB
    max-files-per-analysis: 5000

ollama:
  timeout: 600  # 10 minutes for complex analysis
```

## 🔗 Useful Links

- [Ollama Official Website](https://ollama.com)
- [Ollama Windows Installation](https://ollama.com/download/windows)
- [DeepSeek R1 Model](https://ollama.com/library/deepseek-r1)
- [Spring Boot Documentation](https://docs.spring.io/spring-boot/docs/current/reference/htmlsingle/)

## 📞 Quick Support

### If you're still having issues:
1. **Restart your computer** (ensures all PATH changes take effect)
2. **Check Windows Defender** (might be blocking Ollama)
3. **Run as Administrator** (if permission issues occur)
4. **Check available disk space** (models require several GB)

---

**Next Steps After Setup:**
1. Restart your terminal
2. Run `ollama serve`
3. Test with `ollama list`
4. Start the AI Code Analyzer application
5. Visit http://localhost:8080

✅ **Setup Complete!** Your AI Code Analyzer should now work with local Ollama inference.
