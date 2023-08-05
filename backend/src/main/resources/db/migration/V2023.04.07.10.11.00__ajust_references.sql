ALTER TABLE public.document_file_clicked DROP CONSTRAINT fk_document_file_clicked_document_file_id;
ALTER TABLE public.document_file_clicked ADD CONSTRAINT fk_document_file_clicked_document_file_id FOREIGN KEY (document_file_id) REFERENCES public.document_file(id) ON DELETE RESTRICT ON UPDATE RESTRICT;
ALTER TABLE public.document_file_clicked DROP CONSTRAINT fk_document_file_clicked_user_id;
ALTER TABLE public.document_file_clicked ADD CONSTRAINT fk_document_file_clicked_user_id FOREIGN KEY (user_id) REFERENCES public."user"(id) ON DELETE RESTRICT ON UPDATE CASCADE;

ALTER TABLE public.document_file_notified DROP CONSTRAINT fk_document_file_notified_document_file_id;
ALTER TABLE public.document_file_notified ADD CONSTRAINT fk_document_file_notified_document_file_id FOREIGN KEY (document_file_id) REFERENCES public.document_file(id) ON DELETE RESTRICT ON UPDATE RESTRICT;
ALTER TABLE public.document_file_notified DROP CONSTRAINT fk_document_file_notified_user_id;
ALTER TABLE public.document_file_notified ADD CONSTRAINT fk_document_file_notified_user_id FOREIGN KEY (user_id) REFERENCES public."user"(id) ON DELETE RESTRICT ON UPDATE RESTRICT;

ALTER TABLE public.document_file DROP CONSTRAINT fk_document_file_document_id;
ALTER TABLE public.document_file ADD CONSTRAINT fk_document_file_document_id FOREIGN KEY (document_id) REFERENCES public."document"(id) ON DELETE RESTRICT ON UPDATE RESTRICT;
ALTER TABLE public.document_file DROP CONSTRAINT fk_document_file_file_id;
ALTER TABLE public.document_file ADD CONSTRAINT fk_document_file_file_id FOREIGN KEY (file_id) REFERENCES public.sys_file(id) ON DELETE RESTRICT ON UPDATE RESTRICT;

ALTER TABLE public.document_comment DROP CONSTRAINT fk_document_comment_creator_id;
ALTER TABLE public.document_comment ADD CONSTRAINT fk_document_comment_creator_id FOREIGN KEY (created_by) REFERENCES public."user"(id) ON DELETE RESTRICT ON UPDATE RESTRICT;
ALTER TABLE public.document_comment DROP CONSTRAINT fk_document_comment_document_id;
ALTER TABLE public.document_comment ADD CONSTRAINT fk_document_comment_document_id FOREIGN KEY (document_id) REFERENCES public."document"(id) ON DELETE RESTRICT ON UPDATE RESTRICT;
