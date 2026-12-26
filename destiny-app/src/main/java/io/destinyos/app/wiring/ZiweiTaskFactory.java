package io.destinyos.app.wiring;

import io.destinyos.api.dto.ScenarioRunRequest;
import io.destinyos.api.dto.ZiweiRequest;
import io.destinyos.api.service.EngineTaskFactory;
import io.destinyos.engines.ziwei.ZiweiEngine;
import io.destinyos.engines.ziwei.ZiweiInput;
import io.destinyos.execution.EngineTask;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Optional;
import org.springframework.stereotype.Component;

/** See {@link TarotTaskFactory} for the split. The engine itself reports a missing hour or gender. */
@Component
public class ZiweiTaskFactory implements EngineTaskFactory {

    private final ZiweiEngine engine;

    public ZiweiTaskFactory(ZiweiEngine engine) {
        this.engine = engine;
    }

    @Override
    public Optional<EngineTask<?, ?>> createTask(ScenarioRunRequest request) {
        ZiweiRequest ziwei = request.ziwei();
        if (ziwei == null || ziwei.birthDate() == null) {
            return Optional.empty();
        }
        LocalDate date = ziwei.birthDate();
        LocalTime time = ziwei.birthTime();
        if (time != null) {
            LocalDateTime solar = BirthInstants.solar(LocalDateTime.of(date, time),
                    BaziTaskFactory.parseRegion(ziwei.region()), ziwei.longitude());
            date = solar.toLocalDate();
            time = solar.toLocalTime();
        }
        return Optional.of(EngineTask.of(engine, new ZiweiInput(date, time,
                BaziTaskFactory.parseGender(ziwei.gender()))));
    }
}
