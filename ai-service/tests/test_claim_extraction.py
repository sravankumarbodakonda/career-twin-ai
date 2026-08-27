from app.services.claim_extraction import _candidate_lines, _categorize, extract_claims


def test_candidate_lines_filters_short_and_strips_bullets():
    raw_text = "- Built a REST API with Spring Boot\n\nOK\n* Certified AWS Solutions Architect Associate"
    lines = _candidate_lines(raw_text)
    assert lines == ["Built a REST API with Spring Boot", "Certified AWS Solutions Architect Associate"]


def test_categorize_certification():
    assert _categorize("AWS Certified Solutions Architect Associate") == "certification"


def test_categorize_project():
    assert _categorize("Built a REST API with Spring Boot and JWT authentication") == "project"


def test_categorize_experience():
    assert _categorize("Worked as a backend engineer for three years") == "experience"


def test_categorize_defaults_to_skill():
    assert _categorize("Proficient in Java, Python, and SQL") == "skill"


def test_categorize_does_not_false_positive_on_substring_of_keyword():
    # "knowledge" contains "led" as a substring; word-boundary matching must not
    # miscategorize this as "experience" the way a naive `in` check would.
    assert _categorize("Working knowledge of React and modern frontend development") == "skill"


def test_extract_claims_returns_one_claim_per_substantive_line():
    raw_text = "Built a REST API with Spring Boot\nCertified AWS Solutions Architect"
    claims = extract_claims(raw_text)

    assert len(claims) == 2
    assert claims[0].category == "project"
    assert claims[1].category == "certification"
    assert all(len(c.embedding) > 0 for c in claims)


def test_extract_claims_returns_empty_for_blank_text():
    assert extract_claims("") == []
