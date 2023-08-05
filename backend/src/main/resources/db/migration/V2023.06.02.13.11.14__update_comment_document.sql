ALTER TABLE document_comment ADD COLUMN comment_answered_id bigint null;
ALTER TABLE document_comment ADD CONSTRAINT fk_document_comment_answered_id FOREIGN KEY (comment_answered_id) REFERENCES document_comment(id);
