package rr;

import java.util.*;

/** One student record. Dates are stored as yyyy-MM-dd text, like the earlier versions of the app. */
public final class Student {
    public int id;
    public String name = "", studentId = "", country = "", email = "", phone = "", homeAddress = "";
    public String visaExpiry = "", passportNumber = "", passportExpiry = "", notes = "";
    public String studyStatus = "Studying", renewalStatus = "Not yet";
    public String emailSentDate = "", customMissingDocuments = "";
    public boolean emailSent, documentsReceived, passportReceived, applicationSubmitted, renewalComplete;
    public boolean passportReturned, archived;
    public boolean checklistPassportReceived, photoReceived /* visa copy */, formsReceived /* attendance slip */;
    public boolean otherDocumentsReceived, lastResultReceived;

    public Student copy() {
        Student s = new Student();
        s.id = id; s.name = name; s.studentId = studentId; s.country = country; s.email = email; s.phone = phone;
        s.homeAddress = homeAddress; s.visaExpiry = visaExpiry; s.passportNumber = passportNumber;
        s.passportExpiry = passportExpiry; s.notes = notes; s.studyStatus = studyStatus; s.renewalStatus = renewalStatus;
        s.emailSentDate = emailSentDate; s.customMissingDocuments = customMissingDocuments;
        s.emailSent = emailSent; s.documentsReceived = documentsReceived; s.passportReceived = passportReceived;
        s.applicationSubmitted = applicationSubmitted; s.renewalComplete = renewalComplete;
        s.passportReturned = passportReturned; s.archived = archived;
        s.checklistPassportReceived = checklistPassportReceived; s.photoReceived = photoReceived;
        s.formsReceived = formsReceived; s.otherDocumentsReceived = otherDocumentsReceived;
        s.lastResultReceived = lastResultReceived;
        return s;
    }

    /** Make the four progress flags agree with the renewal status. */
    public void applyStatusFlags(String status) {
        renewalStatus = status;
        switch (status) {
            case "Collected" -> setFlags(true, true, false, false);
            case "Submitted to EMGS" -> setFlags(true, true, true, false);
            case "Done" -> setFlags(true, true, true, true);
            default -> setFlags(false, false, false, false);
        }
    }

    private void setFlags(boolean d, boolean p, boolean a, boolean c) {
        documentsReceived = d; passportReceived = p; applicationSubmitted = a; renewalComplete = c;
    }

    public Map<String, Object> toMap() {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", id); m.put("name", name); m.put("student_id", studentId); m.put("country", country);
        m.put("email", email); m.put("phone", phone); m.put("home_address", homeAddress);
        m.put("visa_expiry", visaExpiry); m.put("passport_number", passportNumber); m.put("passport_expiry", passportExpiry);
        m.put("notes", notes); m.put("study_status", studyStatus); m.put("renewal_status", renewalStatus);
        m.put("email_sent", emailSent); m.put("email_sent_date", emailSentDate);
        m.put("documents_received", documentsReceived); m.put("passport_received", passportReceived);
        m.put("application_submitted", applicationSubmitted); m.put("renewal_complete", renewalComplete);
        m.put("passport_returned", passportReturned); m.put("archived", archived);
        m.put("checklist_passport_received", checklistPassportReceived); m.put("visa_copy_received", photoReceived);
        m.put("attendance_slip_received", formsReceived); m.put("other_documents_received", otherDocumentsReceived);
        m.put("last_result_received", lastResultReceived); m.put("custom_missing_documents", customMissingDocuments);
        return m;
    }

    public static Student fromMap(Map<String, Object> m) {
        Student s = new Student();
        s.id = (int) Long.parseLong(Json.str(m.getOrDefault("id", "0")));
        s.name = Json.str(m.get("name")); s.studentId = Json.str(m.get("student_id")); s.country = Json.str(m.get("country"));
        s.email = Json.str(m.get("email")); s.phone = Json.str(m.get("phone")); s.homeAddress = Json.str(m.get("home_address"));
        s.visaExpiry = Json.str(m.get("visa_expiry")); s.passportNumber = Json.str(m.get("passport_number"));
        s.passportExpiry = Json.str(m.get("passport_expiry")); s.notes = Json.str(m.get("notes"));
        s.studyStatus = Json.str(m.get("study_status")); s.renewalStatus = Json.str(m.get("renewal_status"));
        if (s.renewalStatus.isEmpty()) s.renewalStatus = "Waiting for documents";
        s.emailSentDate = Json.str(m.get("email_sent_date"));
        s.emailSent = bool(m.get("email_sent")); s.documentsReceived = bool(m.get("documents_received"));
        s.passportReceived = bool(m.get("passport_received")); s.applicationSubmitted = bool(m.get("application_submitted"));
        s.renewalComplete = bool(m.get("renewal_complete")); s.passportReturned = bool(m.get("passport_returned"));
        s.archived = bool(m.get("archived")); s.checklistPassportReceived = bool(m.get("checklist_passport_received"));
        s.photoReceived = bool(m.get("visa_copy_received")); s.formsReceived = bool(m.get("attendance_slip_received"));
        s.otherDocumentsReceived = bool(m.get("other_documents_received")); s.lastResultReceived = bool(m.get("last_result_received"));
        s.customMissingDocuments = Json.str(m.get("custom_missing_documents"));
        return s;
    }

    private static boolean bool(Object o) { return o instanceof Boolean b ? b : "1".equals(Json.str(o)) || "true".equalsIgnoreCase(Json.str(o)); }
}
