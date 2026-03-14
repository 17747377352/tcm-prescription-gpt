package com.tcm.backend.modules.herb.service.impl;

import com.tcm.backend.common.exception.BusinessException;
import com.tcm.backend.modules.herb.dto.HerbQueryRequest;
import com.tcm.backend.modules.herb.dto.HerbSaveRequest;
import com.tcm.backend.modules.herb.entity.Herb;
import com.tcm.backend.modules.herb.entity.HerbPairContraindication;
import com.tcm.backend.modules.herb.mapper.HerbMapper;
import com.tcm.backend.modules.herb.service.HerbService;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class HerbServiceImpl implements HerbService {

    private static final DateTimeFormatter DRAFT_CODE_FORMATTER = DateTimeFormatter.ofPattern("yyyyMMddHHmmssSSS");

    private final HerbMapper herbMapper;

    public HerbServiceImpl(HerbMapper herbMapper) {
        this.herbMapper = herbMapper;
    }

    @Override
    public List<Herb> listHerbs(HerbQueryRequest request) {
        return herbMapper.selectList(request);
    }

    @Override
    public Long createHerb(HerbSaveRequest request) {
        validateDoseRange(request.getDosageMinG(), request.getDosageMaxG());
        if (herbMapper.countByHerbCode(request.getHerbCode()) > 0) {
            throw new BusinessException(400, "药材编码已存在");
        }
        Herb herb = buildHerb(request);
        herbMapper.insert(herb);
        return herb.getId();
    }

    @Override
    public void updateHerb(Long id, HerbSaveRequest request) {
        Herb current = herbMapper.selectById(id);
        if (current == null) {
            throw new BusinessException(404, "药材不存在");
        }
        validateDoseRange(request.getDosageMinG(), request.getDosageMaxG());
        Herb herb = buildHerb(request);
        herb.setId(id);
        if (herbMapper.countByHerbCodeExcludeId(herb) > 0) {
            throw new BusinessException(400, "药材编码已存在");
        }
        herbMapper.updateById(herb);
    }

    @Override
    public Long resolveHerbIdForDraft(String herbName, String caution) {
        if (!StringUtils.hasText(herbName)) {
            throw new BusinessException(400, "处方草稿中存在空药材名");
        }
        Herb herb = herbMapper.selectByNameOrAlias(herbName.trim());
        if (herb != null) {
            return herb.getId();
        }

        Herb draftHerb = new Herb();
        draftHerb.setHerbCode("AUTO_" + LocalDateTime.now().format(DRAFT_CODE_FORMATTER));
        draftHerb.setName(herbName.trim());
        draftHerb.setCategoryName("AI_DRAFT");
        draftHerb.setUsageGuidance(caution);
        draftHerb.setToxicityLevel(0);
        draftHerb.setPregnancyContraindication(0);
        draftHerb.setStatus("DRAFT");
        herbMapper.insert(draftHerb);
        return draftHerb.getId();
    }

    @Override
    public Herb getHerb(Long id) {
        Herb herb = herbMapper.selectById(id);
        if (herb == null) {
            throw new BusinessException(404, "药材不存在");
        }
        return herb;
    }

    @Override
    public List<HerbPairContraindication> listContraindications(Long herbId) {
        getHerb(herbId);
        return herbMapper.selectContraindicationsByHerbId(herbId);
    }

    @Override
    public Map<Long, Herb> getHerbMap(List<Long> herbIds) {
        if (herbIds == null || herbIds.isEmpty()) {
            return Collections.emptyMap();
        }
        List<Herb> herbs = herbMapper.selectByIds(herbIds);
        Map<Long, Herb> herbMap = new LinkedHashMap<Long, Herb>();
        for (Herb herb : herbs) {
            herbMap.put(herb.getId(), herb);
        }
        return herbMap;
    }

    private Herb buildHerb(HerbSaveRequest request) {
        Herb herb = new Herb();
        herb.setHerbCode(request.getHerbCode());
        herb.setName(request.getName());
        herb.setAliasName(request.getAliasName());
        herb.setPinyin(request.getPinyin());
        herb.setLatinName(request.getLatinName());
        herb.setCategoryName(request.getCategoryName());
        herb.setSource(request.getSource());
        herb.setProcessingSpec(request.getProcessingSpec());
        herb.setNatureProperty(request.getNatureProperty());
        herb.setFlavor(request.getFlavor());
        herb.setMeridian(request.getMeridian());
        herb.setEfficacy(request.getEfficacy());
        herb.setIndications(request.getIndications());
        herb.setUsageGuidance(request.getUsageGuidance());
        herb.setToxicityLevel(request.getToxicityLevel());
        herb.setDosageMinG(request.getDosageMinG());
        herb.setDosageMaxG(request.getDosageMaxG());
        herb.setPregnancyContraindication(request.getPregnancyContraindication());
        herb.setContraindicationNotes(request.getContraindicationNotes());
        herb.setStatus(StringUtils.hasText(request.getStatus()) ? request.getStatus() : "ACTIVE");
        return herb;
    }

    private void validateDoseRange(BigDecimal dosageMinG, BigDecimal dosageMaxG) {
        if (dosageMinG != null && dosageMaxG != null && dosageMinG.compareTo(dosageMaxG) > 0) {
            throw new BusinessException(400, "最小剂量不能大于最大剂量");
        }
    }
}
