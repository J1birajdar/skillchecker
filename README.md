# SkillChecker — Smart Technical Skill Assessment Platform

Verify whether employees and candidates can actually write working code in the programming languages listed on their resume (`Java`, `Python`, `JavaScript`, `SQL`), built with **Java 17 + Spring Boot 3.4**, **MySQL 8 + Flyway**, and a **light-brown React + Tailwind CSS** UI.

## Key Features
- **Resume Language Verification:** Recruiters add an employee and select the languages claimed on their resume. SkillChecker automatically creates an assessment with one coding challenge per language and a shareable Access Code (e.g., `SC-XXXXXX`).
- **Real Code Execution Engine:** Compiles and runs submitted solutions against sample and hidden test cases with a 5-second timeout using `javac`/`java`, `python`, `node`, and an isolated in-memory H2 SQL sandbox.
- **Skill Verdicts & Reports:** Computes per-language scores, `VERIFIED` / `PARTIAL` / `FAILED` verdicts, language pass rates, and stores all attempts in MySQL.
- **Custom Problem Bank:** Pre-seeded with 6 multi-language challenges and supports adding custom problems and test cases.

## Run Locally
### 1. Backend (`backend/`)
```powershell
cd "C:\jyoti project\skillchecker\backend"
$env:DB_USERNAME="root"
$env:DB_PASSWORD="your_mysql_password"
& "$env:USERPROFILE\.maven\apache-maven-3.9.9\bin\mvn.cmd" spring-boot:run
```

### 2. Frontend (`frontend/`)
```powershell
cd "C:\jyoti project\skillchecker\frontend"
npm.cmd install
npm.cmd run dev
```
Open `http://localhost:5173`.
