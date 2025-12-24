package com.psbc.lease.web.admin.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.psbc.lease.common.exception.LeaseException;
import com.psbc.lease.common.result.ResultCodeEnum;
import com.psbc.lease.model.entity.*;
import com.psbc.lease.model.enums.ItemType;
import com.psbc.lease.web.admin.mapper.*;
import com.psbc.lease.web.admin.service.*;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.psbc.lease.web.admin.vo.apartment.ApartmentDetailVo;
import com.psbc.lease.web.admin.vo.apartment.ApartmentItemVo;
import com.psbc.lease.web.admin.vo.apartment.ApartmentQueryVo;
import com.psbc.lease.web.admin.vo.apartment.ApartmentSubmitVo;
import com.psbc.lease.web.admin.vo.fee.FeeValueVo;
import com.psbc.lease.web.admin.vo.graph.GraphVo;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.psbc.lease.model.entity.ApartmentFacility;
import java.util.ArrayList;
import java.util.List;

/**
 * @author liubo
 * @description 针对表【apartment_info(公寓信息表)】的数据库操作Service实现
 * @createDate 2023-07-24 15:48:00
 */
@Service
public class ApartmentInfoServiceImpl extends ServiceImpl<ApartmentInfoMapper, ApartmentInfo>
        implements ApartmentInfoService {
    @Autowired
    private GraphInfoService graphInfoService;
    @Autowired
    private ApartmentFacilityService apartmentFacilityService;
    @Autowired
    private ApartmentLabelService apartmentLabelService;
    @Autowired
    private ApartmentFeeValueService apartmentFeeValueService;
    @Autowired
    private ApartmentInfoMapper apartmentInfoMapper;
    @Autowired
    private GraphInfoMapper graphInfoMapper;
    @Autowired
    private LabelInfoMapper labelInfoMapper;
    @Autowired
    private FacilityInfoMapper facilityInfoMapper;
    @Autowired
    private FeeValueMapper feeValueMapper;
    @Autowired
    private RoomInfoMapper roomInfoMapper;

    @Override
    public void saveOrUpdateApartment(ApartmentSubmitVo apartmentSubmitVo) {
        // 如果参数携带id，则更新；否则保存
        boolean isUpdate = apartmentSubmitVo.getId()!=null;
        // 先调用父类方法保存或者更新部分数据
        super.saveOrUpdate(apartmentSubmitVo);
        // 如果是更新，则采取先删除再插入策略
        if (isUpdate) {
            // 1、删除图片列表
            // 提供的图片属性只有name和url，并且数据类型为GraphVo，因此需要从GraphInfo查询
            LambdaQueryWrapper<GraphInfo> queryWrapperGraph = new LambdaQueryWrapper<>();
            // 筛选出类型为“公寓”的图片
            queryWrapperGraph.eq(GraphInfo::getItemType, ItemType.APARTMENT);
            // 筛选出id匹配的图片
            queryWrapperGraph.eq(GraphInfo::getItemId, apartmentSubmitVo.getId());
            // 删除
            graphInfoService.remove(queryWrapperGraph);

            // 2、删除配套列表
            LambdaQueryWrapper<ApartmentFacility> queryWrapperFacility = new LambdaQueryWrapper<>();
            queryWrapperFacility.eq(ApartmentFacility::getApartmentId, apartmentSubmitVo.getId());
            apartmentFacilityService.remove(queryWrapperFacility);

            // 3、删除标签列表
            LambdaQueryWrapper<ApartmentLabel> queryWrapperLabel = new LambdaQueryWrapper<>();
            queryWrapperLabel.eq(ApartmentLabel::getApartmentId, apartmentSubmitVo.getId());
            apartmentLabelService.remove(queryWrapperLabel);

            // 4、删除杂费列表
            LambdaQueryWrapper<ApartmentFeeValue> queryWrapperFee = new LambdaQueryWrapper<>();
            queryWrapperFee.eq(ApartmentFeeValue::getApartmentId, apartmentSubmitVo.getId());
            apartmentFeeValueService.remove(queryWrapperFee);
        }
        // 开始插入
        // 1、插入图片列表
        List<GraphVo> graphVoList = apartmentSubmitVo.getGraphVoList();
        if (!graphVoList.isEmpty()) {
            // 将 GraphVo 转录到 GraphInfo
            ArrayList<GraphInfo> graphInfoList = new ArrayList<GraphInfo>();
            for (GraphVo graphVo : graphVoList) {
                // 创建一个新的 graphInfo 对象
                GraphInfo graphInfo = new GraphInfo();
                // 设置属性值
                graphInfo.setName(graphVo.getName());
                graphInfo.setUrl(graphVo.getUrl());
                graphInfo.setItemId(apartmentSubmitVo.getId());
                graphInfo.setItemType(ItemType.APARTMENT);
                // 添加到list
                graphInfoList.add(graphInfo);
            }
            // 插入
            graphInfoService.saveBatch(graphInfoList);
        }

        // 2、插入配套列表
        List<Long> facilityIdList = apartmentSubmitVo.getFacilityInfoIds();
        if (!facilityIdList.isEmpty()) {
            // 创建一个空apartmentFacilityList，将数据转录
            ArrayList<ApartmentFacility> apartmentFacilityList = new ArrayList<>();
            for (Long id : facilityIdList) {
                // 创建一个新对象。设置了@Builder注解的，直接new会报错
                ApartmentFacility apartmentFacility = ApartmentFacility.builder()
                        .apartmentId(apartmentSubmitVo.getId()).facilityId(id).build();
                // 添加到list
                apartmentFacilityList.add(apartmentFacility);
            }
            // 插入
            apartmentFacilityService.saveBatch(apartmentFacilityList);
        }

        // 3、插入标签列表
        List<Long> labelIdList = apartmentSubmitVo.getLabelIds();
        if (!labelIdList.isEmpty()) {
            ArrayList<ApartmentLabel> apartmentLabelList = new ArrayList<>();
            for (Long id : labelIdList) {
                ApartmentLabel apartmentLabel = ApartmentLabel.builder()
                        .apartmentId(apartmentSubmitVo.getId()).labelId(id).build();
                apartmentLabelList.add(apartmentLabel);
            }
            apartmentLabelService.saveBatch(apartmentLabelList);
        }

        // 4、插入杂费列表
        List<Long> feeValueIdList = apartmentSubmitVo.getFeeValueIds();
        if (!feeValueIdList.isEmpty()) {
            ArrayList<ApartmentFeeValue> apartmentFeeValueList = new ArrayList<>();
            for (Long id : feeValueIdList) {
                ApartmentFeeValue apartmentFeeValue = ApartmentFeeValue.builder()
                        .apartmentId(apartmentSubmitVo.getId()).feeValueId(id).build();
                apartmentFeeValueList.add(apartmentFeeValue);
            }
            apartmentFeeValueService.saveBatch(apartmentFeeValueList);
        }
    }

    @Override
    public IPage<ApartmentItemVo> pageApartmentItemByQuery(IPage<ApartmentItemVo> page, ApartmentQueryVo queryVo) {
        return apartmentInfoMapper.pageApartmentItemByQuery(page, queryVo);
    }

    @Override
    public ApartmentDetailVo getDetailById(Long id) {
        // 此处不适用多表查询，而是逐表查询最后组装
        // 1、查询公寓信息
        ApartmentInfo apartmentInfo = apartmentInfoMapper.selectById(id);
        // 2、查询图片列表
        List<GraphVo> graphVoList = graphInfoMapper.selectListByItemTypeAndId(ItemType.APARTMENT, id);
        // 3、查询标签列表
        List<LabelInfo> labelInfoList = labelInfoMapper.selectListByApartmentId(id);
        // 4、查询配套列表
        List<FacilityInfo> facilityInfoList = facilityInfoMapper.selectListByApartmentId(id);
        // 5、查询杂费列表
        List<FeeValueVo> feeValueVoList = feeValueMapper.selectListByApartmentId(id);
        // 组装 (BeanUtils.copyProperties 可以将apartmentInfo的属性值对应复制到apartmentDetailVo)
        ApartmentDetailVo apartmentDetailVo = new ApartmentDetailVo();
        BeanUtils.copyProperties(apartmentInfo, apartmentDetailVo);
        apartmentDetailVo.setGraphVoList(graphVoList);
        apartmentDetailVo.setLabelInfoList(labelInfoList);
        apartmentDetailVo.setFacilityInfoList(facilityInfoList);
        apartmentDetailVo.setFeeValueVoList(feeValueVoList);
        return apartmentDetailVo;
    }

    @Override
    public void removeApartmentInfoById(Long id) {
        // 先检查公寓下是否有房间，若有则拒绝删除
        LambdaQueryWrapper<RoomInfo> queryWrapperRoom = new LambdaQueryWrapper<>();
        queryWrapperRoom.eq(RoomInfo::getApartmentId, id);
        Long cnt = roomInfoMapper.selectCount(queryWrapperRoom);
        if (cnt > 0) {
            throw new LeaseException(ResultCodeEnum.DELETE_ERROR);
        }
        // 1、删除基本信息
        apartmentInfoMapper.deleteById(id);
        // 2、删除图片列表
        LambdaQueryWrapper<GraphInfo> queryWrapperGraph = new LambdaQueryWrapper<>();
        queryWrapperGraph.eq(GraphInfo::getItemType, ItemType.APARTMENT);
        queryWrapperGraph.eq(GraphInfo::getItemId, id);
        graphInfoMapper.delete(queryWrapperGraph);
        // 3、删除标签列表
        LambdaQueryWrapper<ApartmentFacility> queryWrapperFacility = new LambdaQueryWrapper<>();
        queryWrapperFacility.eq(ApartmentFacility::getApartmentId, id);
        apartmentFacilityService.remove(queryWrapperFacility);
        // 4、删除配套列表
        LambdaQueryWrapper<ApartmentLabel> queryWrapperLabel = new LambdaQueryWrapper<>();
        queryWrapperLabel.eq(ApartmentLabel::getApartmentId, id);
        apartmentLabelService.remove(queryWrapperLabel);
        // 5、删除杂费列表
        LambdaQueryWrapper<ApartmentFeeValue> queryWrapperFee = new LambdaQueryWrapper<>();
        queryWrapperFee.eq(ApartmentFeeValue::getApartmentId, id);
        apartmentFeeValueService.remove(queryWrapperFee);
    }
}




