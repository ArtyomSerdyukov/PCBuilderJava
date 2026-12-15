package ru.konfigurator.pc.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

@Entity
@Table(name = "pc_cases")
public class PcCase extends Component {

    /**
     * "All" means the case supports any motherboard form factor.
     * Otherwise it stores a concrete form factor such as "ATX" or "Micro-ATX".
     */
    @Column(nullable = false, length = 64)
    private String formFactor;

    @Column(nullable = false)
    private int maxGpuLength;

    @Column(nullable = false)
    private int maxCoolerHeight;

    public String getFormFactor() {
        return formFactor;
    }

    public void setFormFactor(String formFactor) {
        this.formFactor = formFactor;
    }

    public int getMaxGpuLength() {
        return maxGpuLength;
    }

    public void setMaxGpuLength(int maxGpuLength) {
        this.maxGpuLength = maxGpuLength;
    }

    public int getMaxCoolerHeight() {
        return maxCoolerHeight;
    }

    public void setMaxCoolerHeight(int maxCoolerHeight) {
        this.maxCoolerHeight = maxCoolerHeight;
    }
}
