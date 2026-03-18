# AI Chat Module Quick Start Script

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "  AI Chat Module Startup Check" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

$ErrorActionPreference = "Stop"

# 1. Check Ollama
Write-Host "1. Checking Ollama installation..." -ForegroundColor Yellow
try {
    $ollama = Get-Command ollama -ErrorAction Stop
    Write-Host "   [OK] Ollama is installed" -ForegroundColor Green
} catch {
    Write-Host "   [Error] Ollama is NOT installed." -ForegroundColor Red
    Write-Host "   Please download from: https://ollama.ai/" -ForegroundColor Yellow
    exit 1
}

# 2. Check Ollama Service
Write-Host ""
Write-Host "2. Checking Ollama service status..." -ForegroundColor Yellow
try {
    $response = Invoke-WebRequest -Uri "http://localhost:11434" -TimeoutSec 2 -UseBasicParsing
    Write-Host "   [OK] Ollama service is running" -ForegroundColor Green
} catch {
    Write-Host "   [Info] Ollama service is not running. Starting..." -ForegroundColor Yellow
    Start-Process "ollama" -ArgumentList "serve" -WindowStyle Hidden
    Start-Sleep -Seconds 5
    Write-Host "   [OK] Ollama service started" -ForegroundColor Green
}

# 3. Check Model
Write-Host ""
Write-Host "3. Checking DeepSeek-R1 model..." -ForegroundColor Yellow
try {
    $modelsOutput = ollama list 2>&1 | Out-String
    if ($modelsOutput -match "deepseek-r1:1.5b") {
        Write-Host "   [OK] DeepSeek-R1 1.5b model is installed" -ForegroundColor Green
    } else {
        Write-Host "   [Info] DeepSeek-R1 1.5b model not found. Downloading..." -ForegroundColor Yellow
        Write-Host "   Note: This may take a while (approx 1-2GB)..." -ForegroundColor Yellow
        ollama pull deepseek-r1:1.5b
        if ($?) {
            Write-Host "   [OK] Model downloaded successfully" -ForegroundColor Green
        } else {
            Write-Host "   [Error] Model download failed. Check your network." -ForegroundColor Red
            exit 1
        }
    }
} catch {
    Write-Host "   [Warn] Error checking model: $_" -ForegroundColor Yellow
}

# 4. Check Backend (Maven)
Write-Host ""
Write-Host "4. Checking backend dependencies..." -ForegroundColor Yellow
if (Get-Command mvn -ErrorAction SilentlyContinue) {
    Set-Location -Path "$PSScriptRoot\backend"
    if (Test-Path "target") {
        Write-Host "   [OK] Backend project is compiled" -ForegroundColor Green
    } else {
        Write-Host "   [Info] Backend not compiled. Compiling..." -ForegroundColor Yellow
        try {
            mvn clean compile -DskipTests
            if ($?) {
                Write-Host "   [OK] Backend compiled successfully" -ForegroundColor Green
            } else {
                throw "Maven build failed"
            }
        } catch {
            Write-Host "   [Error] Backend compilation failed" -ForegroundColor Red
            exit 1
        }
    }
} else {
    Write-Host "   [Error] Maven (mvn) not found in PATH." -ForegroundColor Red
    Write-Host "   Cannot start backend service automatically." -ForegroundColor Red
}

# 5. Check Frontend
Write-Host ""
Write-Host "5. Checking frontend dependencies..." -ForegroundColor Yellow
Set-Location -Path "$PSScriptRoot\frontend"
if (Test-Path "node_modules") {
    Write-Host "   [OK] Frontend dependencies installed" -ForegroundColor Green
} else {
    Write-Host "   [Info] Installing frontend dependencies..." -ForegroundColor Yellow
    try {
        npm install
        if ($?) {
            Write-Host "   [OK] Frontend dependencies installed successfully" -ForegroundColor Green
        } else {
            throw "npm install failed"
        }
    } catch {
        Write-Host "   [Error] Frontend dependencies installation failed" -ForegroundColor Red
        exit 1
    }
}

Write-Host ""
Write-Host "========================================" -ForegroundColor Cyan
Write-Host "  Environment Check Completed!" -ForegroundColor Green
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

# 6. Start Backend
if (Get-Command mvn -ErrorAction SilentlyContinue) {
    Write-Host "Starting Backend Service..." -ForegroundColor Yellow
    Start-Process "mvn" -ArgumentList "spring-boot:run" -WorkingDirectory "$PSScriptRoot\backend" -WindowStyle Normal
}

# 7. Start Frontend
Write-Host "Starting Frontend Service..." -ForegroundColor Yellow
Start-Process "npm" -ArgumentList "run", "dev" -WorkingDirectory "$PSScriptRoot\frontend" -WindowStyle Normal

Write-Host ""
Write-Host "========================================" -ForegroundColor Green
Write-Host "  Services Started!" -ForegroundColor Green
Write-Host "========================================" -ForegroundColor Green
Write-Host ""
Write-Host "Backend URL: http://localhost:8080" -ForegroundColor Cyan
Write-Host "Frontend URL: http://localhost:5173" -ForegroundColor Cyan
Write-Host ""
