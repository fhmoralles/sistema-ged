package br.com.thinkproject.ged.infra.jaxrs.exmappers;

public enum EnumFkMapper {

    FK_CATEGORY_COMPANY_ID("fk_category_company_id", "fk_category_company_id"),
    FK_QUESTION_COMPANY_ID("fk_question_company_id", "fk_question_company_id"),
    FK_QUESTION_USER_CREATOR_ID("fk_question_user_creator_id", "fk_question_user_creator_id"),
    FK_QUESTION_USER_MODIFIER_ID("fk_question_user_modifier_id", "fk_question_user_modifier_id"),
    UK_USER_EMAIL_KEY("uk_user_email_key", "uk_user_email_key"),
    FK_USER_COMPANY_COMPANY_ID("fk_user_company_company_id", "fk_user_company_company_id"),
    FK_USER_COMPANY_USER_ID("fk_user_company_user_id", "fk_user_company_user_id"),
    FK_USER_CUSTOMER_CUSTOMER_ID("fk_user_customer_customer_id", "fk_user_customer_customer_id"),
    FK_USER_CUSTOMER_USER_ID("fk_user_customer_user_id", "fk_user_customer_user_id"),
    FK_PROJECT_COMPANY_ID("fk_project_company_id", "fk_project_company_id"),
    FK_PROJECT_CUSTOMER_ID("fk_project_customer_id", "fk_project_customer_id"),
    FK_PROJECT_USER_CREATOR_ID("fk_project_user_creator_id", "fk_project_user_creator_id"),
    FK_PROJECT_USER_MODIFIER_ID("fk_project_user_modifier_id", "fk_project_user_modifier_id"),
    FK_CUSTOMER_USER_CREATOR_ID("fk_customer_user_creator_id", "fk_customer_user_creator_id"),
    FK_PROJECT_FILE_FILE_ID("fk_project_file_file_id", "fk_project_file_file_id"),
    FK_PROJECT_FILE_PROJECT_ID("fk_project_file_project_id", "fk_project_file_project_id"),
    FK_PRODUCT_ITEMS_PRODUCT_ID("fk_product_items_product_id", "fk_product_items_product_id"),
    FK_PRODUCT_ITEMS_PROJECT_ID("fk_product_items_project_id", "fk_product_items_project_id"),
    FK_PRODUCT_ITEMS_USER_CREATOR_ID("fk_product_items_user_creator_id", "fk_product_items_user_creator_id"),
    FK_CATEGORY_USER_CREATOR_ID("fk_category_user_creator_id", "fk_category_user_creator_id"),
    FK_CATEGORY_USER_MODIFIER_ID("fk_category_user_modifier_id", "fk_category_user_modifier_id"),
    FK_CATEGORY_COMPANY_COMPANY_ID("fk_category_company_company_id", "fk_category_company_company_id"),
    FK_COMPANY_USER_CREATOR_ID("fk_company_user_creator_id", "fk_company_user_creator_id"),
    FK_COMPANY_USER_MODIFIER_ID("fk_company_user_modifier_id", "fk_company_user_modifier_id"),
    CHK_CUSTOMER_EMAIL("chk_customer_email", "chk_customer_email"),
    CHK_COMPANY_EMAIL("chk_company_email", "chk_company_email"),
    UK_COMPANY_TAX_ID_KEY("uk_company_tax_id_key", "uk_company_tax_id_key"),
    FK_CUSTOMER_USER_MODIFIER_ID("fk_customer_user_modifier_id", "fk_customer_user_modifier_id"),
    UK_CUSTOMER_TAX_ID_KEY("uk_customer_tax_id_key", "uk_customer_tax_id_key"),
    UK_CUSTOMER_IDENTIFIER_NUMBER("uk_customer_identifier_number", "uk_customer_identifier_number"),
    UK_COMPANY_IDENTIFIER_NUMBER("uk_company_identifier_number", "uk_company_identifier_number"),
    FK_CUSTOMER_COMPANY_COMPANY_ID("fk_customer_company_company_id", "fk_customer_company_company_id"),
    FK_CUSTOMER_COMPANY_CUSTOMER_ID("fk_customer_company_customer_id", "fk_customer_company_customer_id"),
    FK_FORM_COMPANY_ID("fk_form_company_id", "fk_form_company_id"),
    FK_FORM_USER_CREATOR_ID("fk_form_user_creator_id", "fk_form_user_creator_id"),
    FK_FORM_USER_MODIFIER_ID("fk_form_user_modifier_id", "fk_form_user_modifier_id"),
    FK_FORM_QUESTION_FORM_ID("fk_form_question_form_id", "fk_form_question_form_id"),
    FK_FORM_QUESTION_QUESTION_ID("fk_form_question_question_id", "fk_form_question_question_id"),
    FK_FORM_RESULT_CUSTOMER_ID("fk_form_result_customer_id", "fk_form_result_customer_id"),
    FK_FORM_RESULT_FORM_ID("fk_form_result_form_id", "fk_form_result_form_id"),
    FK_FORM_RESULT_PROJECT_ID("fk_form_result_project_id", "fk_form_result_project_id"),
    FK_FORM_RESULT_USER_COMPANY_SIGNED_FILE(
            "fk_form_result_user_company_signed_file",
            "fk_form_result_user_company_signed_file"
    ),
    FK_FORM_RESULT_USER_COMPANY_SIGNED_ID(
            "fk_form_result_user_company_signed_id",
            "fk_form_result_user_company_signed_id"
    ),
    FK_FORM_RESULT_USER_CREATOR_ID("fk_form_result_user_creator_id", "fk_form_result_user_creator_id"),
    FK_FORM_RESULT_USER_CUSTOMER_SIGNED_FILE(
            "fk_form_result_user_customer_signed_file",
            "fk_form_result_user_customer_signed_file"
    ),
    FK_FORM_RESULT_USER_CUSTOMER_SIGNED_ID(
            "fk_form_result_user_customer_signed_id",
            "fk_form_result_user_customer_signed_id"
    ),
    FK_FORM_RESULT_USER_FINISHED_ID("fk_form_result_user_finished_id", "fk_form_result_user_finished_id"),
    FK_FORM_RESULT_USER_INITIATED_ID(
            "fk_form_result_user_initiated_id",
            "fk_form_result_user_initiated_id"
    ),
    FK_FORM_RESULT_USER_MODIFIER_ID("fk_form_result_user_modifier_id", "fk_form_result_user_modifier_id"),
    FK_FORM_RESULT_QUESTION_FILE1_ID("fk_form_result_question_file1_id", "fk_form_result_question_file1_id"),
    FK_FORM_RESULT_QUESTION_FILE2_ID("fk_form_result_question_file2_id", "fk_form_result_question_file2_id"),
    FK_FORM_RESULT_QUESTION_FORM_QUESTION_ID(
            "fk_form_result_question_form_question_id",
            "fk_form_result_question_form_question_id"
    ),
    FK_FORM_RESULT_QUESTION_FORM_RESULT_ID(
            "fk_form_result_question_form_result_id",
            "fk_form_result_question_form_result_id"
    ),
    FK_FORM_RESULT_QUESTION_USER_CREATOR_ID(
            "fk_form_result_question_user_creator_id",
            "fk_form_result_question_user_creator_id"
    ),
    FK_FORM_RESULT_QUESTION_USER_MODIFIER_ID(
            "fk_form_result_question_user_modifier_id",
            "fk_form_result_question_user_modifier_id"
    ),
    FK_FORM_RESULT_QUESTION_ATTACHMENT_ID("form_result_question_attachment_id", "form_result_question_attachment_id"),
    FK_FORM_RESULT_USER_AUTHORIZED_FORM_RESULT_ID(
            "fk_form_result_user_authorized_form_result_id",
            "fk_form_result_user_authorized_form_result_id"
    ),
    FK_FORM_RESULT_USER_AUTHORIZED_USER_ID(
            "fk_form_result_user_authorized_user_id",
            "fk_form_result_user_authorized_user_id"
    ),
    FORM_RESULT_QUESTION_ANSWER_1_ATTACHMENT_ID(
            "form_result_question_answer_1_attachment_id",
            "form_result_question_answer_1_attachment_id"
    ),
    FORM_RESULT_QUESTION_ANSWER_2_ATTACHMENT_ID(
            "form_result_question_answer_2_attachment_id",
            "form_result_question_answer_2_attachment_id"
    ),
    FK_PRODUCT_FILE_ID("fk_product_file_id", "fk_product_file_id"),
    FK_PRODUCT_TYPE_ID("fk_product_type_id", "fk_product_type_id"),
    FK_PRODUCT_CATEGORY_CATEGORY_ID("fk_product_category_category_id", "fk_product_category_category_id"),
    FK_PRODUCT_CATEGORY_USER_CREATOR_ID("fk_product_category_user_creator_id", "fk_product_category_user_creator_id"),
    FK_PRODUCT_CATEGORY_PRODUCT_ID("fk_product_category_product_id", "fk_product_category_product_id"),
    FK_PRODUCT_COMPANY_COMPANY_ID("fk_product_company_company_id", "fk_product_company_company_id"),
    FK_PRODUCT_COMPANY_USER_CREATOR_ID("fk_product_company_user_creator_id", "fk_product_company_user_creator_id"),
    FK_PRODUCT_COMPANY_PRODUCT_ID("fk_product_company_product_id", "fk_product_company_product_id"),
    FK_PRODUCT_FILE_USER_CREATOR_ID("fk_product_file_user_creator_id", "fk_product_file_user_creator_id"),
    FK_PRODUCT_FILE_FILE_ID("fk_product_file_file_id", "fk_product_file_file_id"),
    FK_PRODUCT_FILE_PRODUCT_ID("fk_product_file_product_id", "fk_product_file_product_id"),
    FK_PRODUCT_GALLERY_USER_CREATOR_ID("fk_product_gallery_user_creator_id", "fk_product_gallery_user_creator_id"),
    FK_PRODUCT_GALLERY_FILE_ID("fk_product_gallery_file_id", "fk_product_gallery_file_id"),
    FK_PRODUCT_GALLERY_PRODUCT_ID("fk_product_gallery_product_id", "fk_product_gallery_product_id"),
    FK_PRODUCT_TYPE_USER_CREATOR_ID("fk_product_type_user_creator_id", "fk_product_type_user_creator_id"),
    FK_PRODUCT_TYPE_USER_MODIFIER_ID("fk_product_type_user_modifier_id", "fk_product_type_user_modifier_id"),
    FK_PRODUCT_TYPE_COMPANY_COMPANY_ID("fk_product_type_company_company_id", "fk_product_type_company_company_id"),
    FK_PRODUCT_TYPE_COMPANY_PRODUCT_TYPE_ID(
            "fk_product_type_company_product_type_id",
            "fk_product_type_company_product_type_id"
    ),
    FK_EXPENSE_TYPE_USER_CREATOR_ID("fk_expense_type_user_creator_id", "fk_expense_type_user_creator_id"),
    FK_EXPENSE_TYPE_USER_MODIFIER_ID("fk_expense_type_user_modifier_id", "fk_expense_type_user_modifier_id");

    private String key;
    private String value;

    EnumFkMapper(String key, String value) {
        this.key = key;
        this.value = value;
    }

    EnumFkMapper(String key, EnumFkMapper value) {
        this.key = key;
        this.value = value.getValue();
    }

    public String getKey() {
        return key;
    }

    public void setKey(String key) {
        this.key = key;
    }

    public String getValue() {
        return value;
    }

    public void setValue(String value) {
        this.value = value;
    }
}
