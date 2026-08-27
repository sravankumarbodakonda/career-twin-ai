from app.services.job_parsing import parse_job_description, parse_requirements


def test_parse_requirements_drops_section_headers():
    raw_description = "Requirements:\n- 3+ years of Java experience\n- Experience with Spring Boot\nAbout us:\nWe are a great company."
    requirements = parse_requirements(raw_description)

    assert "Requirements:" not in requirements
    assert "About us:" not in requirements
    assert "3+ years of Java experience" in requirements
    assert "Experience with Spring Boot" in requirements


def test_parse_job_description_returns_embedding():
    requirements, embedding = parse_job_description("Must know Java and Spring Boot for this role")

    assert isinstance(requirements, list)
    assert len(embedding) > 0
