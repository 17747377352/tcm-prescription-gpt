package com.tcm.backend.modules.consultation.mapper;

import com.tcm.backend.modules.consultation.dto.ConsultationQueryRequest;
import com.tcm.backend.modules.consultation.entity.ConsultationRecord;
import com.tcm.backend.modules.consultation.vo.ConsultationDetailVO;
import com.tcm.backend.modules.consultation.vo.ConsultationListVO;
import java.math.BigDecimal;
import java.util.List;

public interface ConsultationRecordMapper {

    int insert(ConsultationRecord consultationRecord);

    int updateById(ConsultationRecord consultationRecord);

    int updateAiAnalysisById(ConsultationRecord consultationRecord);

    int updateResultTokenById(ConsultationRecord consultationRecord);

    List<ConsultationListVO> selectList(ConsultationQueryRequest request);

    ConsultationDetailVO selectDetailById(Long id);

    ConsultationDetailVO selectDetailByResultToken(String resultToken);

    ConsultationRecord selectById(Long id);

    ConsultationRecord selectByResultToken(String resultToken);

    int countById(Long id);
}
