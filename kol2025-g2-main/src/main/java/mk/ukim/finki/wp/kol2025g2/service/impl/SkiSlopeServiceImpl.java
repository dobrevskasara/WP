package mk.ukim.finki.wp.kol2025g2.service.impl;

import lombok.AllArgsConstructor;
import mk.ukim.finki.wp.kol2025g2.model.SkiResort;
import mk.ukim.finki.wp.kol2025g2.model.SkiSlope;
import mk.ukim.finki.wp.kol2025g2.model.SlopeDifficulty;
import mk.ukim.finki.wp.kol2025g2.model.exceptions.InvalidSkiSlopeIdException;
import mk.ukim.finki.wp.kol2025g2.repository.SkiResortRepository;
import mk.ukim.finki.wp.kol2025g2.repository.SkiSlopeRepository;
import mk.ukim.finki.wp.kol2025g2.service.SkiSlopeService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.util.List;

import static mk.ukim.finki.wp.kol2025g2.service.FieldFilterSpecification.*;


@Service
@AllArgsConstructor
public class SkiSlopeServiceImpl implements SkiSlopeService {
    private final SkiSlopeRepository skiSlopeRepository;
    private final SkiResortRepository skiResortRepository;

    @Override
    public List<SkiSlope> listAll() {
        return skiSlopeRepository.findAll();
    }

    @Override
    public SkiSlope findById(Long id) {
        return skiSlopeRepository.findById(id).orElseThrow(InvalidSkiSlopeIdException::new);
    }

    @Override
    public SkiSlope create(String name, Integer length, SlopeDifficulty difficulty, Long skiResort) {
        if (name == null || name.isEmpty() || length == null) {
            throw new IllegalArgumentException();
        }

        SkiResort resort = skiResortRepository.findById(skiResort)
                .orElseThrow(IllegalArgumentException::new);

        SkiSlope slope = new SkiSlope(name, length, difficulty, resort, false);
        return skiSlopeRepository.save(slope);
    }

    @Override
    public SkiSlope update(Long id, String name, Integer length, SlopeDifficulty difficulty, Long skiResort) {
        SkiSlope slope = findById(id);

        if (name != null && !name.isEmpty()) slope.setName(name);
        if (length != null) slope.setLength(length);
        if (difficulty != null) slope.setDifficulty(difficulty);
        if (skiResort != null) {
            SkiResort resort = skiResortRepository.findById(skiResort)
                    .orElseThrow(IllegalArgumentException::new);
            slope.setSkiResort(resort);
        }

        return skiSlopeRepository.save(slope);
    }

    @Override
    public SkiSlope delete(Long id) {
        SkiSlope slope = findById(id);
        skiSlopeRepository.delete(slope);
        return slope;
    }

    @Override
    public SkiSlope close(Long id) {
        SkiSlope slope = findById(id);
        if (!slope.isClosed()) {
            slope.setClosed(true);
            skiSlopeRepository.save(slope);
        }
        return slope;
    }

    @Override
    public Page<SkiSlope> findPage(String name, Integer length, SlopeDifficulty difficulty, Long skiResort, int pageNum, int pageSize) {
        Specification<SkiSlope> specification = Specification.allOf(
                filterContainsText(SkiSlope.class, "name", name),
                greaterThan(SkiSlope.class, "length", length),
                filterEquals(SkiSlope.class, "skiResort.id", skiResort),
                filterEqualsV(SkiSlope.class, "difficulty", difficulty)
        );

        return this.skiSlopeRepository.findAll(
                specification,
                PageRequest.of(pageNum, pageSize)
        );
    }
}
