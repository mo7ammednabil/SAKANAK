
from app.retrieval import (
    upsert_document,
    delete_document,
    collection
)

document_type = "faq"
document_id = "TEST_001"

# 1. Add document
result = upsert_document(
    document_type=document_type,
    document_id=document_id,
    text="Test question: How can I find student housing?",
    metadata={
        "category": "testing",
        "language": "en"
    }
)

print("ADD:", result)

# 2. Verify document exists
stored = collection.get(
    ids=["faq_TEST_001"]
)

print("EXISTS AFTER ADD:", len(stored["ids"]) == 1)

# 3. Update document
upsert_document(
    document_type=document_type,
    document_id=document_id,
    text="Updated test question: How can I find affordable housing?",
    metadata={
        "category": "testing",
        "language": "en"
    }
)

updated = collection.get(
    ids=["faq_TEST_001"],
    include=["documents"]
)

print("UPDATED TEXT:", updated["documents"][0])

# 4. Delete document
result = delete_document(
    document_type=document_type,
    document_id=document_id
)

print("DELETE:", result)

# 5. Verify deletion
deleted = collection.get(
    ids=["faq_TEST_001"]
)

print("EXISTS AFTER DELETE:", len(deleted["ids"]) == 1)
