# ResumeIQ: AI Resume Analyzer & Interview Coach

Upload a resume (PDF or pasted text) and a job description. ResumeIQ returns a match score,
matched and missing skills, resume improvements, and tailored interview questions with a
practice mode. Results are saved per user.

## Features
- JWT login with BCrypt password hashing
- PDF resume upload with text extraction (Apache PDFBox)
- AI analysis through Google Gemini, returned as structured JSON
- Interview practice mode: tailored questions with answer tips
- Personal history of past analyses, with delete
- Per-user daily limit to protect the AI quota

## Design decisions
- **Provider-independent AI layer:** an `AiClient` interface with a `GeminiClient` and a
  `MockAiClient`, chosen by a property. The app also runs with no API key.
- **Prompt-injection defense:** resume and job text are treated as data inside tags, our
  wrapper tags are stripped from user input, and the model is told never to follow instructions inside them.
- **Structured output:** the AI is asked for JSON, which is parsed into Java records, range-checked and normalized.
- **Resilience:** request timeouts, and separate friendly errors for quota exhausted (429), bad key or model (502) and timeouts (504).
- **No DB transaction during the AI call**, because it is slow.
- **Privacy:** the PDF is processed in memory and discarded, and the resume text is never stored. Only the analysis result is saved.
- **Upload validation:** 2 MB size limit, PDF signature check, page limit, and password-protected PDFs rejected.
- **Authorization:** analyses are looked up by id and owner email, so users cannot read each other's data.

## Tech Stack
Java 17, Spring Boot, Spring Security, Spring Data JPA, Hibernate, JWT, MySQL,
RestClient, Google Gemini API, Apache PDFBox, Maven, HTML, CSS, JavaScript, Bootstrap 5

## API
| Method | Endpoint | Access |
|---|---|---|
| POST | `/api/auth/register`, `/api/auth/login` | Public |
| POST | `/api/resume/extract` (PDF upload) | Logged in |
| POST | `/api/analyses` | Logged in |
| GET | `/api/analyses` | Logged in (own history) |
| GET / DELETE | `/api/analyses/{id}` | Logged in (owner only) |

## Screenshots

### Analyze a resume
![Analyze](screenshots/analyze.png)

### History
![History](screenshots/history.png)

### Login and Register
| Login | Register |
|---|---|
| ![Login](screenshots/login.png) | ![Register](screenshots/register.png) |

<!-- After adding screenshots/result.png and screenshots/interview.png, uncomment:
### AI result: score, skill gaps and improvements
![Result](screenshots/result.png)

### Interview practice mode
![Interview practice](screenshots/interview.png)
-->

## Run Locally
1. Install JDK 17 and MySQL 8. The database `resumeiq_db` is created automatically.
2. Copy `src/main/resources/application-local.properties.example` to
   `application-local.properties` and set your MySQL password and a JWT secret (32+ characters).
3. Run `ResumeiqApplication` and open http://localhost:8081. It uses the mock AI by default.
4. For real AI, create a key in Google AI Studio and set in `application-local.properties`:
   ```
   ai.provider=gemini
   ai.gemini.api-key=YOUR_KEY
   ai.gemini.model=MODEL_NAME_FROM_AI_STUDIO
   ```

## Possible Improvements
- Refresh tokens and HttpOnly cookies instead of localStorage
- OCR for scanned PDFs, and streaming AI responses
- Unit and integration tests, and Docker deployment
