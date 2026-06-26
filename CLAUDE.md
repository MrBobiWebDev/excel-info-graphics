# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project Overview

**SQN Proposal Portal** — веб-приложение для создания и управления коммерческими предложениями (КП) с персистентностью в БД. Приложение работает на Spring Boot 3.2.0 с H2 БД.

**Текущее состояние**: Полностью функциональное приложение для редактирования КП с 11 разделами, система разделов работает через contenteditable, стили оптимизированы для печати на A4.

## Technology Stack

- **Framework**: Spring Boot 3.2.0 (Maven)
- **Persistence**: Spring Data JPA + Hibernate ORM
- **Database**: H2 (embedded, dev) — jdbc:h2:./proposal_db
- **Templating**: Thymeleaf
- **Frontend**: Vanilla JS + CSS (Gilroy font)
- **Server**: Apache Tomcat 10.1.16 (port 8080)

## Project Structure

```
src/main/java/com/proposal/
  ├── model/
  │   ├── CommercialProposal.java      (JPA Entity, main document)
  │   ├── ProposalSection.java         (JPA Entity, 11 numbered sections)
  │   ├── ProposalStage.java           (JPA Entity, flexible stages)
  │   ├── ProposalStatus.java          (Enum: DRAFT, IN_PROGRESS, READY_FOR_REVIEW, APPROVED)
  │   ├── Industry.java                (Enum for filtering)
  │   └── ServiceType.java             (Enum for filtering)
  ├── repository/
  │   ├── CommercialProposalRepository.java
  │   ├── ProposalSectionRepository.java
  │   └── ProposalStageRepository.java
  ├── service/
  │   └── ProposalService.java         (All CRUD, @Transactional)
  └── controller/
      └── ProposalController.java      (Routes: /proposals, /proposal/{id}, etc.)

src/main/resources/
  ├── templates/
  │   ├── proposal-list.html           (List all KP with filters)
  │   └── proposal-editor.html         (Edit KP with sidebar + contenteditable sections)
  ├── static/css/
  │   └── style.css                    (A4 page sizing, line-height: 1.1, font: Gilroy)
  └── application.properties           (H2 config, JPA settings)
```

## Key Data Model

**CommercialProposal** (JPA Entity):
- `id`: Long (auto-generated)
- `status`: ProposalStatus (default DRAFT)
- `createdAt`, `updatedAt`: LocalDateTime
- `sections`: Map<Integer, ProposalSection> (11 sections, @MapKey by sectionNumber)
- `stages`: List<ProposalStage> (flexible, user-defined)
- `dateInfo`, `personInfo`, `salutation`: String (metadata fields)
- `industry`, `serviceType`, `clientName`, `region`, `bestPractice`: Filtering/metadata

**ProposalSection** (JPA Entity):
- `id`: Long
- `sectionNumber`: int (1-11, used as @MapKey)
- `name`, `description`, `content`: String (large text)
- `completed`: boolean
- `proposal`: ManyToOne with CascadeType.ALL

**ProposalStage** (JPA Entity):
- `id`: Long
- `number`, `title`, `subtitle`, `content`: String
- `proposal`: ManyToOne with CascadeType.ALL

## 11 Proposal Sections

1. Шапка документа (Header with logo/contacts)
2. Данные клиента (Date, person info)
3. Обращение (Salutation)
4. Вступление (Introduction paragraph)
5. Описание задачи клиента (Task description)
6. Этапы работ (Work stages)
7. Сроки (Timeline)
8. Стоимость (Cost)
9. Условия оплаты (Payment conditions)
10. Финальный блок (Conclusion)
11. Проверка документа (QA/verification)

## UI/UX Notes

- **A4 Page Layout**: 210mm × 297mm with proper padding (2.75cm left, 2.25cm right)
- **Font**: Gilroy Light, 12pt body, 11.5pt metadata, 10pt headers
- **Line Height**: 1.1 for compact layout (page break by line, not by paragraph)
- **Styling**: 
  - Meta info (date, person) has `line-height: 1.0, margin-bottom: 2px`
  - `.sheet-content` has `padding: 15px, padding-left: 20px`
  - Blue left border: `border-left: 3px solid rgb(46, 117, 182)`
  - No left vertical line (removed `.document-sheet::before`)

- **Sidebar**: Fixed 280px width, shows all 11 sections + template library
- **Sections Management**: Buttons "+" to add sections, complete checkbox, inline editing

## Common Commands

```bash
# Build and run
mvn clean spring-boot:run

# Build JAR
mvn clean package

# Run tests
mvn test

# Run single test
mvn test -Dtest=ClassName#methodName

# Access app
http://localhost:8080

# Access H2 console (inspect/manage DB)
http://localhost:8080/h2-console
```

## Key Service Methods

**ProposalService**:
- `createNewProposal()` — creates new KP with 11 initialized sections
- `getProposalById(id)`, `getAllProposals()` — fetch
- `updateSection(proposalId, sectionId, content)` — edit section content
- `markSectionAsCompleted(id)`, `markSectionAsIncomplete(id)` — toggle completion
- `updateProposalField(id, fieldName, value)` — update metadata (dateInfo, personInfo, etc.)
- `keepOnlyRequiredSections(id)` — clear all sections except 4, 5, 6 (used for template reduction)
- `deepCopyProposal(source)` — full deep copy with all relationships

**ProposalController**:
- `GET /proposals` → list all (proposal-list.html)
- `GET /proposal/new` → create new, redirect to editor
- `GET /proposal/{id}` → view/edit (proposal-editor.html)
- `POST /proposal/{id}/update-field` → save metadata field
- `POST /proposal/{id}/delete` → delete KP
- `POST /proposal/{id}/keep-only-required` → template mode (clear non-essential sections)

## Frontend Interactivity

- **Contenteditable**: All text in proposal is `contenteditable="true"` with `onblur` handlers
- **JavaScript Handlers**: saveDateInfo(), saveSalutation(), updateSection(), etc. → fetch POST to `/proposal/{id}/update-field`
- **Sidebar**: Dynamic section template list (green "+ Добавить" buttons)
- **Auto-Save**: Every blur event on contenteditable saves to DB via AJAX

## CSS File Organization (style.css)

- `.document-sheet`: A4 sizing (210mm × 297mm)
- `.sheet-content`: Main content area (flex:1, overflow:visible for pagination)
- `.meta-line`: Red metadata text (11.5pt, line-height:1.0)
- `.sheet-header`: Logo + company info grid layout
- `.sidebar`: Fixed sidebar with progress bar + section checklist
- Responsive breakpoints for mobile/print

## Database & JPA Config

- **H2 Location**: `./proposal_db.mv.db` (in project root)
- **DDL**: `spring.jpa.hibernate.ddl-auto=update` (auto-create/update schema)
- **Dialect**: H2Dialect (auto-detected)
- **Cascade**: CascadeType.ALL with orphanRemoval=true for sections/stages
- **Fetch**: FetchType.EAGER for relationships (load all sections/stages eagerly)

## Recent Implementation Notes

1. **Font Unification**: All text uses Gilroy font (via @font-face), fallback to system fonts
2. **Line Height Optimization**: Reduced from 1.6 to 1.1 for compact A4 pagination
3. **Sidebar Removal**: Left blue line removed (deleted `.document-sheet::before`)
4. **Meta Section**: Moved down with `padding-top: 400px` to follow header section
5. **Template Mode**: Button to "keep only required sections" (4, 5, 6) for streamlined proposals
6. **Contenteditable Sections**: All metadata fields use `contenteditable="true"` with AJAX auto-save
7. **A4 Pagination**: No scrollbar, overflow:visible to allow natural page breaks

## Important Notes for Future Work

- **No hard-coded section counts**: Section count is dynamic (11 by default, but model supports any number)
- **Timezone**: All DateTime uses system default (check application.properties if UTC needed)
- **File Uploads**: Not yet implemented (prepare for future DOCX/PDF export)
- **Authentication**: Not implemented (currently no user login)
- **Validation**: Minimal (trust internal code, validate only at system boundaries)
- **Tests**: No test suite yet (integration tests would need embedded H2)

## Git & Deployment

- **No CI/CD yet**: Manual `mvn clean package` for deployment
- **H2 is embedded**: No separate DB installation needed
- **Production DB**: Can switch to PostgreSQL by updating pom.xml + application.properties

## Session Continuity

When resuming work in a new chat:
1. Always confirm the app is running: `curl -s http://localhost:8080 | grep -i title`
2. If not, run: `cd "/c/Users/diana/OneDrive/Рабочий стол/Коммерческое предложение" && mvn spring-boot:run`
3. If compilation errors, run `mvn clean` first
4. For CSS changes to take effect, always restart the app + hard-refresh browser (Ctrl+Shift+R)
5. Check `/tmp/app*.log` for recent startup logs if needed
