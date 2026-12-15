package ru.konfigurator.pc.web.dto;

public class BuildRequest {

    private Long processorId;
    private Long motherboardId;
    private Long caseId;
    private Long videoCardId;
    private Long coolerId;
    private Long ramId;
    private Long storageId;
    private Long powerUnitId;

    public BuildRequest() {
    }

    public BuildRequest copy() {
        BuildRequest copy = new BuildRequest();
        copy.processorId = processorId;
        copy.motherboardId = motherboardId;
        copy.caseId = caseId;
        copy.videoCardId = videoCardId;
        copy.coolerId = coolerId;
        copy.ramId = ramId;
        copy.storageId = storageId;
        copy.powerUnitId = powerUnitId;
        return copy;
    }

    public boolean isEmpty() {
        return processorId == null
                && motherboardId == null
                && caseId == null
                && videoCardId == null
                && coolerId == null
                && ramId == null
                && storageId == null
                && powerUnitId == null;
    }

    public Long getProcessorId() {
        return processorId;
    }

    public void setProcessorId(Long processorId) {
        this.processorId = processorId;
    }

    public Long getMotherboardId() {
        return motherboardId;
    }

    public void setMotherboardId(Long motherboardId) {
        this.motherboardId = motherboardId;
    }

    public Long getCaseId() {
        return caseId;
    }

    public void setCaseId(Long caseId) {
        this.caseId = caseId;
    }

    public Long getVideoCardId() {
        return videoCardId;
    }

    public void setVideoCardId(Long videoCardId) {
        this.videoCardId = videoCardId;
    }

    public Long getCoolerId() {
        return coolerId;
    }

    public void setCoolerId(Long coolerId) {
        this.coolerId = coolerId;
    }

    public Long getRamId() {
        return ramId;
    }

    public void setRamId(Long ramId) {
        this.ramId = ramId;
    }

    public Long getStorageId() {
        return storageId;
    }

    public void setStorageId(Long storageId) {
        this.storageId = storageId;
    }

    public Long getPowerUnitId() {
        return powerUnitId;
    }

    public void setPowerUnitId(Long powerUnitId) {
        this.powerUnitId = powerUnitId;
    }
}
