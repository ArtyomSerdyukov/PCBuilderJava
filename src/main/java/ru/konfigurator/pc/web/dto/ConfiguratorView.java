package ru.konfigurator.pc.web.dto;

import ru.konfigurator.pc.domain.CpuCooler;
import ru.konfigurator.pc.domain.Motherboard;
import ru.konfigurator.pc.domain.PcCase;
import ru.konfigurator.pc.domain.PowerUnit;
import ru.konfigurator.pc.domain.Processor;
import ru.konfigurator.pc.domain.RamModule;
import ru.konfigurator.pc.domain.Storage;
import ru.konfigurator.pc.domain.VideoCard;

import java.math.BigDecimal;
import java.util.List;

public record ConfiguratorView(
        BuildRequest request,
        List<Processor> processors,
        List<Motherboard> motherboards,
        List<PcCase> cases,
        List<VideoCard> videoCards,
        List<CpuCooler> coolers,
        List<RamModule> ramModules,
        List<Storage> storages,
        List<PowerUnit> powerUnits,
        List<SelectedComponent> selected,
        List<String> messages,
        BigDecimal total,
        boolean complete
) {
}
