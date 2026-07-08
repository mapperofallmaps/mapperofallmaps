package com.mapperofallmaps.agentinteractions.domain;

import java.time.Instant;

/**
 * A single interaction with an agent. Fields are shared across channels;
 * channel-specific fields are populated according to {@link #type}.
 */
public class Interaction {

    private Long id;
    private Long agentId;
    private InteractionType type;
    private Instant occurredAt;
    private String notes;
    private Instant createdAt;
    private Instant updatedAt;

    // Email-specific fields
    private String fromAddress;
    private String toAddress;
    private String subject;

    // Phone-specific fields
    private String phoneNumber;
    private Integer durationSeconds;
    private CallOutcome callOutcome;

    // In-person-specific fields
    private String location;
    private Integer durationMinutes;

    public Interaction() {
    }

    public static Interaction email(Long agentId, Instant occurredAt, String notes,
                                     String fromAddress, String toAddress, String subject) {
        Interaction interaction = new Interaction();
        interaction.agentId = agentId;
        interaction.type = InteractionType.EMAIL;
        interaction.occurredAt = occurredAt;
        interaction.notes = notes;
        interaction.fromAddress = fromAddress;
        interaction.toAddress = toAddress;
        interaction.subject = subject;
        return interaction;
    }

    public static Interaction phone(Long agentId, Instant occurredAt, String notes,
                                     String phoneNumber, Integer durationSeconds, CallOutcome callOutcome) {
        Interaction interaction = new Interaction();
        interaction.agentId = agentId;
        interaction.type = InteractionType.PHONE;
        interaction.occurredAt = occurredAt;
        interaction.notes = notes;
        interaction.phoneNumber = phoneNumber;
        interaction.durationSeconds = durationSeconds;
        interaction.callOutcome = callOutcome;
        return interaction;
    }

    public static Interaction inPerson(Long agentId, Instant occurredAt, String notes,
                                        String location, Integer durationMinutes) {
        Interaction interaction = new Interaction();
        interaction.agentId = agentId;
        interaction.type = InteractionType.IN_PERSON;
        interaction.occurredAt = occurredAt;
        interaction.notes = notes;
        interaction.location = location;
        interaction.durationMinutes = durationMinutes;
        return interaction;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getAgentId() {
        return agentId;
    }

    public void setAgentId(Long agentId) {
        this.agentId = agentId;
    }

    public InteractionType getType() {
        return type;
    }

    public void setType(InteractionType type) {
        this.type = type;
    }

    public Instant getOccurredAt() {
        return occurredAt;
    }

    public void setOccurredAt(Instant occurredAt) {
        this.occurredAt = occurredAt;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Instant updatedAt) {
        this.updatedAt = updatedAt;
    }

    public String getFromAddress() {
        return fromAddress;
    }

    public void setFromAddress(String fromAddress) {
        this.fromAddress = fromAddress;
    }

    public String getToAddress() {
        return toAddress;
    }

    public void setToAddress(String toAddress) {
        this.toAddress = toAddress;
    }

    public String getSubject() {
        return subject;
    }

    public void setSubject(String subject) {
        this.subject = subject;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public Integer getDurationSeconds() {
        return durationSeconds;
    }

    public void setDurationSeconds(Integer durationSeconds) {
        this.durationSeconds = durationSeconds;
    }

    public CallOutcome getCallOutcome() {
        return callOutcome;
    }

    public void setCallOutcome(CallOutcome callOutcome) {
        this.callOutcome = callOutcome;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public Integer getDurationMinutes() {
        return durationMinutes;
    }

    public void setDurationMinutes(Integer durationMinutes) {
        this.durationMinutes = durationMinutes;
    }
}
