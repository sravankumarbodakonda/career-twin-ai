// Mirrors the files in seed-data/ so the UI can offer one-click demo data instead of
// requiring a manual file picker or copy-paste. Keep this in sync with seed-data/*.txt
// if those files change.

export const SAMPLE_RESUME_TEXT = `Jordan Rivera
Software Engineer

Skills
Proficient in Java, Spring Boot, and REST API design.
Experienced with PostgreSQL and relational schema design.
Comfortable with Python for scripting and data processing.
Familiar with Docker and containerized deployment workflows.
Working knowledge of React and modern frontend development.

Projects
Built a REST API with Spring Boot and JWT authentication for a personal finance tracker.
Developed a Python data pipeline that processes CSV exports into a PostgreSQL warehouse.
Created a Docker Compose setup to run a multi-service application locally.
Implemented a React dashboard that visualizes API usage metrics.

Experience
Worked as a backend engineer maintaining a Java Spring Boot monolith for three years.
Responsible for on-call rotation and incident response for a production payments service.
Led the migration of a legacy SOAP API to a REST-based architecture.

Certifications
AWS Certified Solutions Architect Associate.
Certified Scrum Master.
`;

export interface SampleJobPosting {
  key: string;
  label: string;
  title: string;
  company: string;
  rawDescription: string;
}

export const SAMPLE_JOB_POSTINGS: SampleJobPosting[] = [
  {
    key: "backend-engineer",
    label: "Backend Engineer — Acme Payments",
    title: "Backend Engineer",
    company: "Acme Payments",
    rawDescription: `Backend Engineer - Acme Payments

We are looking for a Backend Engineer to join our platform team.

Requirements:
Must have 3+ years of experience with Java and Spring Boot.
Strong understanding of PostgreSQL and relational database design.
Experience building and maintaining REST APIs in production.
Familiarity with Docker and container-based deployment.
Comfortable working in an on-call rotation for a production service.
AWS certification is a plus.
Experience with Kubernetes is a plus.

About us:
Acme Payments builds infrastructure for small business payments processing.
`,
  },
  {
    key: "ai-engineer",
    label: "AI Engineer — Beacon Analytics",
    title: "AI Engineer",
    company: "Beacon Analytics",
    rawDescription: `AI Engineer - Beacon Analytics

We are hiring an AI Engineer to help build our next generation of LLM-powered products.

Requirements:
Experience with Python and building production data pipelines.
Hands-on experience building RAG pipelines with a vector database.
Familiarity with LangChain or a similar LLM orchestration framework.
Experience with REST API design and backend service integration.
Comfortable working with Docker for local development and deployment.
Experience with PostgreSQL or another relational database is a plus.

About us:
Beacon Analytics builds AI-assisted analytics tools for mid-market retailers.
`,
  },
];
