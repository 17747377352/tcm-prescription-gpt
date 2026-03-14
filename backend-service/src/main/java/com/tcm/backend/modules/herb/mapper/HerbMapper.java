package com.tcm.backend.modules.herb.mapper;

import com.tcm.backend.modules.herb.dto.HerbQueryRequest;
import com.tcm.backend.modules.herb.dto.HerbSaveRequest;
import com.tcm.backend.modules.herb.entity.Herb;
import com.tcm.backend.modules.herb.entity.HerbPairContraindication;
import java.util.List;

public interface HerbMapper {

    List<Herb> selectList(HerbQueryRequest request);

    int insert(Herb herb);

    int updateById(Herb herb);

    int countByHerbCode(String herbCode);

    int countByHerbCodeExcludeId(Herb herb);

    Herb selectByNameOrAlias(String keyword);

    Herb selectById(Long id);

    List<Herb> selectByIds(List<Long> ids);

    List<HerbPairContraindication> selectContraindicationsByHerbId(Long herbId);
}
