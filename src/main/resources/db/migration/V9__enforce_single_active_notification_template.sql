-- Only one template version may be active for a key/channel/locale.
-- Template activation first deactivates siblings in the same transaction.
CREATE UNIQUE INDEX uq_notification_template_single_active
    ON notification_templates (template_key, channel, locale)
    WHERE active = TRUE;
