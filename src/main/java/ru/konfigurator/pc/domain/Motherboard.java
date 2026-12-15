package ru.konfigurator.pc.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

@Entity
@Table(name = "motherboards")
public class Motherboard extends Component {

    @Column(nullable = false, length = 64)
    private String socket;

    @Column(nullable = false, length = 64)
    private String chipset;

    @Column(nullable = false, length = 64)
    private String formFactor;

    @Column(nullable = false, length = 32)
    private String ramType;

    public String getSocket() {
        return socket;
    }

    public void setSocket(String socket) {
        this.socket = socket;
    }

    public String getChipset() {
        return chipset;
    }

    public void setChipset(String chipset) {
        this.chipset = chipset;
    }

    public String getFormFactor() {
        return formFactor;
    }

    public void setFormFactor(String formFactor) {
        this.formFactor = formFactor;
    }

    public String getRamType() {
        return ramType;
    }

    public void setRamType(String ramType) {
        this.ramType = ramType;
    }
}
