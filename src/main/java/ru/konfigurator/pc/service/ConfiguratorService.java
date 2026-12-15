package ru.konfigurator.pc.service;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.konfigurator.pc.domain.BaseEntity;
import ru.konfigurator.pc.domain.Component;
import ru.konfigurator.pc.domain.CpuCooler;
import ru.konfigurator.pc.domain.Motherboard;
import ru.konfigurator.pc.domain.PcCase;
import ru.konfigurator.pc.domain.PowerUnit;
import ru.konfigurator.pc.domain.Processor;
import ru.konfigurator.pc.domain.RamModule;
import ru.konfigurator.pc.domain.Storage;
import ru.konfigurator.pc.domain.VideoCard;
import ru.konfigurator.pc.repository.CpuCoolerRepository;
import ru.konfigurator.pc.repository.MotherboardRepository;
import ru.konfigurator.pc.repository.PcCaseRepository;
import ru.konfigurator.pc.repository.PowerUnitRepository;
import ru.konfigurator.pc.repository.ProcessorRepository;
import ru.konfigurator.pc.repository.RamModuleRepository;
import ru.konfigurator.pc.repository.StorageRepository;
import ru.konfigurator.pc.repository.VideoCardRepository;
import ru.konfigurator.pc.web.dto.BuildRequest;
import ru.konfigurator.pc.web.dto.ConfiguratorView;
import ru.konfigurator.pc.web.dto.SelectedComponent;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

@Service
@Transactional(readOnly = true)
public class ConfiguratorService {

    private final ProcessorRepository processorRepository;
    private final MotherboardRepository motherboardRepository;
    private final PcCaseRepository pcCaseRepository;
    private final VideoCardRepository videoCardRepository;
    private final CpuCoolerRepository cpuCoolerRepository;
    private final RamModuleRepository ramModuleRepository;
    private final StorageRepository storageRepository;
    private final PowerUnitRepository powerUnitRepository;

    public ConfiguratorService(ProcessorRepository processorRepository,
                               MotherboardRepository motherboardRepository,
                               PcCaseRepository pcCaseRepository,
                               VideoCardRepository videoCardRepository,
                               CpuCoolerRepository cpuCoolerRepository,
                               RamModuleRepository ramModuleRepository,
                               StorageRepository storageRepository,
                               PowerUnitRepository powerUnitRepository) {
        this.processorRepository = processorRepository;
        this.motherboardRepository = motherboardRepository;
        this.pcCaseRepository = pcCaseRepository;
        this.videoCardRepository = videoCardRepository;
        this.cpuCoolerRepository = cpuCoolerRepository;
        this.ramModuleRepository = ramModuleRepository;
        this.storageRepository = storageRepository;
        this.powerUnitRepository = powerUnitRepository;
    }

    public ConfiguratorView render(BuildRequest input) {
        BuildRequest request = input == null ? new BuildRequest() : input.copy();
        List<String> messages = new ArrayList<>();

        Processor processor = find(processorRepository, request.getProcessorId());
        Motherboard motherboard = find(motherboardRepository, request.getMotherboardId());
        PcCase pcCase = find(pcCaseRepository, request.getCaseId());
        VideoCard videoCard = find(videoCardRepository, request.getVideoCardId());
        CpuCooler cooler = find(cpuCoolerRepository, request.getCoolerId());
        RamModule ram = find(ramModuleRepository, request.getRamId());
        Storage storage = find(storageRepository, request.getStorageId());
        PowerUnit powerUnit = find(powerUnitRepository, request.getPowerUnitId());

        if (processor == null) {
            motherboard = null;
            request.setMotherboardId(null);
            pcCase = null;
            request.setCaseId(null);
            videoCard = null;
            request.setVideoCardId(null);
            cooler = null;
            request.setCoolerId(null);
            ram = null;
            request.setRamId(null);
            powerUnit = null;
            request.setPowerUnitId(null);
        }

        if (motherboard != null && !isMotherboardCompatible(processor, motherboard)) {
            messages.add("Материнская плата несовместима с выбранным процессором.");
            motherboard = null;
            request.setMotherboardId(null);
            pcCase = null;
            request.setCaseId(null);
            videoCard = null;
            request.setVideoCardId(null);
            cooler = null;
            request.setCoolerId(null);
            ram = null;
            request.setRamId(null);
            powerUnit = null;
            request.setPowerUnitId(null);
        }

        if (pcCase != null && !isCaseCompatible(motherboard, pcCase)) {
            messages.add("Корпус не подходит под форм-фактор материнской платы.");
            pcCase = null;
            request.setCaseId(null);
            videoCard = null;
            request.setVideoCardId(null);
            cooler = null;
            request.setCoolerId(null);
            powerUnit = null;
            request.setPowerUnitId(null);
        }

        if (videoCard != null && !isVideoCardCompatible(pcCase, videoCard)) {
            messages.add("Видеокарта не помещается в выбранный корпус.");
            videoCard = null;
            request.setVideoCardId(null);
            powerUnit = null;
            request.setPowerUnitId(null);
        }

        if (cooler != null && !isCoolerCompatible(processor, pcCase, cooler)) {
            messages.add("Кулер несовместим с процессором или не помещается в корпус.");
            cooler = null;
            request.setCoolerId(null);
        }

        if (ram != null && !isRamCompatible(motherboard, ram)) {
            messages.add("Оперативная память несовместима с материнской платой.");
            ram = null;
            request.setRamId(null);
        }

        if (powerUnit != null && !isPowerUnitCompatible(processor, videoCard, powerUnit)) {
            messages.add("Блок питания слишком слабый для выбранной сборки.");
            powerUnit = null;
            request.setPowerUnitId(null);
        }

        List<Processor> processors = processorRepository.findAllByOrderByTitleAsc();

        List<Motherboard> motherboards = processor == null
                ? List.of()
                : motherboardRepository.findCompatible(
                        processor.getSocket(),
                        parseChipsets(processor.getChipsetTypes()));

        List<PcCase> cases = motherboard == null
                ? List.of()
                : pcCaseRepository.findCompatible(normalizeFormFactor(motherboard.getFormFactor()));

        List<VideoCard> videoCards = pcCase == null
                ? List.of()
                : videoCardRepository.findCompatible(pcCase.getMaxGpuLength());

        List<CpuCooler> coolers = (processor == null || pcCase == null)
                ? List.of()
                : cpuCoolerRepository.findCompatible(processor.getSocket(), pcCase.getMaxCoolerHeight());

        List<RamModule> ramModules = motherboard == null
                ? List.of()
                : ramModuleRepository.findByRamTypeOrderByTitleAsc(motherboard.getRamType());

        List<Storage> storages = storageRepository.findAllByOrderByTitleAsc();

        List<PowerUnit> powerUnits = (processor == null || videoCard == null)
                ? List.of()
                : powerUnitRepository.findCompatible(
                        processor.getPowerConsumption() + videoCard.getPowerConsumption());

        List<SelectedComponent> selected = List.of(
                toSelected("Процессор", processor),
                toSelected("Материнская плата", motherboard),
                toSelected("Корпус", pcCase),
                toSelected("Видеокарта", videoCard),
                toSelected("Кулер", cooler),
                toSelected("Оперативная память", ram),
                toSelected("Накопитель", storage),
                toSelected("Блок питания", powerUnit)
        );

        BigDecimal total = selected.stream()
                .filter(SelectedComponent::selected)
                .map(SelectedComponent::price)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        boolean complete = selected.stream().allMatch(SelectedComponent::selected) && messages.isEmpty();

        return new ConfiguratorView(
                request,
                processors,
                motherboards,
                cases,
                videoCards,
                coolers,
                ramModules,
                storages,
                powerUnits,
                selected,
                messages,
                total,
                complete
        );
    }

    private SelectedComponent toSelected(String type, Component component) {
        if (component == null) {
            return SelectedComponent.missing(type);
        }
        return new SelectedComponent(
                type,
                component.getId(),
                component.getTitle(),
                component.getPrice(),
                component.getImageUrl(),
                component.getShopUrl(),
                component.getDescription(),
                true
        );
    }

    private boolean isMotherboardCompatible(Processor processor, Motherboard motherboard) {
        if (processor == null) {
            return false;
        }
        boolean socketMatches = processor.getSocket().equalsIgnoreCase(motherboard.getSocket());
        boolean chipsetMatches = parseChipsets(processor.getChipsetTypes())
                .contains(motherboard.getChipset().toLowerCase(Locale.ROOT));
        return socketMatches && chipsetMatches;
    }

    private boolean isCaseCompatible(Motherboard motherboard, PcCase pcCase) {
        if (motherboard == null) {
            return false;
        }
        return pcCase.getFormFactor().equalsIgnoreCase("All")
                || pcCase.getFormFactor().equalsIgnoreCase(normalizeFormFactor(motherboard.getFormFactor()));
    }

    private boolean isVideoCardCompatible(PcCase pcCase, VideoCard videoCard) {
        return pcCase != null && videoCard.getLengthMm() <= pcCase.getMaxGpuLength();
    }

    private boolean isCoolerCompatible(Processor processor, PcCase pcCase, CpuCooler cooler) {
        if (processor == null || pcCase == null) {
            return false;
        }
        return socketSupported(cooler, processor.getSocket())
                && cooler.getHeightMm() <= pcCase.getMaxCoolerHeight();
    }

    private boolean isRamCompatible(Motherboard motherboard, RamModule ram) {
        return motherboard != null && motherboard.getRamType().equalsIgnoreCase(ram.getRamType());
    }

    private boolean isPowerUnitCompatible(Processor processor, VideoCard videoCard, PowerUnit powerUnit) {
        if (processor == null || videoCard == null) {
            return false;
        }
        int requiredPower = processor.getPowerConsumption() + videoCard.getPowerConsumption();
        return powerUnit.getWattage() > requiredPower;
    }

    private boolean socketSupported(CpuCooler cooler, String socket) {
        return Arrays.stream(cooler.getSocketSupport().split(","))
                .map(String::trim)
                .anyMatch(value -> value.equalsIgnoreCase(socket));
    }

    private List<String> parseChipsets(String chipsetTypes) {
        return Arrays.stream(chipsetTypes.split(","))
                .map(String::trim)
                .filter(value -> !value.isEmpty())
                .map(value -> value.toLowerCase(Locale.ROOT))
                .toList();
    }

    private String normalizeFormFactor(String formFactor) {
        String value = formFactor == null ? "" : formFactor.trim();
        return switch (value.toLowerCase(Locale.ROOT)) {
            case "microatx", "micro-atx", "matx" -> "Micro-ATX";
            case "standard-atx", "atx" -> "ATX";
            case "mini-itx", "miniitx" -> "Mini-ITX";
            default -> value;
        };
    }

    private <T extends BaseEntity> T find(JpaRepository<T, Long> repository, Long id) {
        return id == null ? null : repository.findById(id).orElse(null);
    }
}
