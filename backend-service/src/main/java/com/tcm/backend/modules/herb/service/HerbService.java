package com.tcm.backend.modules.herb.service;

import com.tcm.backend.modules.herb.dto.HerbQueryRequest;
import com.tcm.backend.modules.herb.dto.HerbSaveRequest;
import com.tcm.backend.modules.herb.entity.Herb;
import com.tcm.backend.modules.herb.entity.HerbPairContraindication;
import java.util.List;
import java.util.Map;

public interface HerbService {

    List<Herb> listHerbs(HerbQueryRequest request);

    Long createHerb(HerbSaveRequest request);

    void updateHerb(Long id, HerbSaveRequest request);

    Long resolveHerbIdForDraft(String herbName, String caution);

    Herb getHerb(Long id);

    List<HerbPairContraindication> listContraindications(Long herbId);

    Map<Long, Herb> getHerbMap(List<Long> herbIds);
}
