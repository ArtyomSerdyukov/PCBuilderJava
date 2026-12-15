package ru.konfigurator.pc.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

@Entity
@Table(name = "cpu_coolers")
public class CpuCooler extends Component {

    /**
     * Comma-separated list of supported sockets, e.g. "LGA1700,AM4,AM5".
     */
    @Column(nullable = false)
    private String socketSupport;

    @Column(nullable = false)
    private int heightMm;

    public String getSocketSupport() {
        return socketSupport;
    }

    public void setSocketSupport(String socketSupport) {
        this.socketSupport = socketSupport;
    }

    public int getHeightMm() {
        return heightMm;
    }

    public void setHeightMm(int heightMm) {
        this.heightMm = heightMm;
    }
}
