package ru.konfigurator.pc.service;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import ru.konfigurator.pc.domain.AppUser;
import ru.konfigurator.pc.domain.Build;
import ru.konfigurator.pc.domain.BuildItem;
import ru.konfigurator.pc.repository.BuildRepository;
import ru.konfigurator.pc.web.dto.ConfiguratorView;
import ru.konfigurator.pc.web.dto.SelectedComponent;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
@Transactional
public class BuildService {

    private static final DateTimeFormatter TITLE_FORMAT = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");

    private final BuildRepository buildRepository;

    public BuildService(BuildRepository buildRepository) {
        this.buildRepository = buildRepository;
    }

    public Build save(AppUser user, ConfiguratorView view) {
        if (!view.complete()) {
            throw new IllegalStateException("Нельзя сохранить неполную сборку");
        }

        Build build = new Build();
        build.setUser(user);
        build.setTitle("Сборка от " + LocalDateTime.now().format(TITLE_FORMAT));
        build.setTotal(view.total());

        for (SelectedComponent component : view.selected()) {
            if (!component.selected()) {
                continue;
            }
            BuildItem item = new BuildItem();
            item.setComponentType(component.type());
            item.setComponentId(component.id());
            item.setTitle(component.title());
            item.setPrice(component.price());
            item.setImageUrl(component.imageUrl());
            build.addItem(item);
        }

        return buildRepository.save(build);
    }

    @Transactional(readOnly = true)
    public Build get(AppUser user, Long id) {
        Build build = buildRepository.findByIdWithItems(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Сборка не найдена"));
        if (!build.getUser().getId().equals(user.getId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Нет доступа к этой сборке");
        }
        return build;
    }

    @Transactional(readOnly = true)
    public List<Build> findByUser(AppUser user) {
        return buildRepository.findByUserWithItems(user);
    }
}
