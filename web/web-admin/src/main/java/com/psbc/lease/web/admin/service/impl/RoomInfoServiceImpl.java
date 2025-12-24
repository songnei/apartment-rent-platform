package com.psbc.lease.web.admin.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.psbc.lease.common.constant.RedisConstant;
import com.psbc.lease.model.entity.*;
import com.psbc.lease.model.enums.ItemType;
import com.psbc.lease.web.admin.mapper.*;
import com.psbc.lease.web.admin.service.*;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.psbc.lease.web.admin.vo.attr.AttrValueVo;
import com.psbc.lease.web.admin.vo.graph.GraphVo;
import com.psbc.lease.web.admin.vo.room.RoomDetailVo;
import com.psbc.lease.web.admin.vo.room.RoomItemVo;
import com.psbc.lease.web.admin.vo.room.RoomQueryVo;
import com.psbc.lease.web.admin.vo.room.RoomSubmitVo;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @author liubo
 * @description 针对表【room_info(房间信息表)】的数据库操作Service实现
 * @createDate 2023-07-24 15:48:00
 */
@Service
public class RoomInfoServiceImpl extends ServiceImpl<RoomInfoMapper, RoomInfo>
        implements RoomInfoService {
    @Autowired
    private GraphInfoService graphInfoService;
    @Autowired
    private RoomAttrValueService roomAttrValueService;
    @Autowired
    private RoomFacilityService roomFacilityService;
    @Autowired
    private RoomLabelService roomLabelService;
    @Autowired
    private RoomPaymentTypeService roomPaymentTypeService;
    @Autowired
    private RoomLeaseTermService roomLeaseTermService;
    @Autowired
    private RoomInfoMapper roomInfoMapper;
    @Autowired
    private ApartmentInfoMapper apartmentInfoMapper;
    @Autowired
    private GraphInfoMapper graphInfoMapper;
    @Autowired
    private AttrValueMapper attrValueMapper;
    @Autowired
    private FacilityInfoMapper facilityInfoMapper;
    @Autowired
    private LabelInfoMapper labelInfoMapper;
    @Autowired
    private PaymentTypeMapper paymentTypeMapper;
    @Autowired
    private LeaseTermMapper leaseTermMapper;
    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    @Override
    public void saveOrUpdateRoom(RoomSubmitVo roomSubmitVo) {
        // 先更新房间基本信息
        super.saveOrUpdate(roomSubmitVo);
        // 先判断是更新还是保存
        boolean isUpdate = roomSubmitVo.getId() != null;
        // 先删除
        if (isUpdate) {
            // 删除图片列表
            LambdaQueryWrapper<GraphInfo> queryWrapperGraph = new LambdaQueryWrapper<>();
            queryWrapperGraph.eq(GraphInfo::getItemType, ItemType.ROOM);
            queryWrapperGraph.eq(GraphInfo::getItemId, roomSubmitVo.getId());
            graphInfoService.remove(queryWrapperGraph);
            // 删除属性信息列表
            LambdaQueryWrapper<RoomAttrValue> queryWrapperAttr = new LambdaQueryWrapper<>();
            queryWrapperAttr.eq(RoomAttrValue::getRoomId, roomSubmitVo.getId());
            roomAttrValueService.remove(queryWrapperAttr);
            // 删除配套信息列表
            LambdaQueryWrapper<RoomFacility> queryWrapperFacility = new LambdaQueryWrapper<>();
            queryWrapperFacility.eq(RoomFacility::getRoomId, roomSubmitVo.getId());
            roomFacilityService.remove(queryWrapperFacility);
            // 删除标签信息列表
            LambdaQueryWrapper<RoomLabel> queryWrapperLable = new LambdaQueryWrapper<>();
            queryWrapperLable.eq(RoomLabel::getRoomId, roomSubmitVo.getId());
            roomLabelService.remove(queryWrapperLable);
            // 删除支付方式列表
            LambdaQueryWrapper<RoomPaymentType> queryWrapperPaymentType = new LambdaQueryWrapper<>();
            queryWrapperPaymentType.eq(RoomPaymentType::getRoomId, roomSubmitVo.getId());
            roomPaymentTypeService.remove(queryWrapperPaymentType);
            // 删除可选租期列表
            LambdaQueryWrapper<RoomLeaseTerm> queryWrapperLeaseTerm = new LambdaQueryWrapper<>();
            queryWrapperLeaseTerm.eq(RoomLeaseTerm::getRoomId, roomSubmitVo.getId());
            roomLeaseTermService.remove(queryWrapperLeaseTerm);

            // 删除缓存
            String key = RedisConstant.APP_ROOM_PREFIX + roomSubmitVo.getId();
            redisTemplate.delete(key);
        }
        // 开始保存
        // 保存图片列表
        List<GraphVo> graphVoList = roomSubmitVo.getGraphVoList();
        if (!graphVoList.isEmpty()) {
            for (GraphVo graphVo : graphVoList) {
                GraphInfo graphInfo = new GraphInfo();
                graphInfo.setName(graphVo.getName());
                graphInfo.setItemType(ItemType.ROOM);
                graphInfo.setItemId(roomSubmitVo.getId());
                graphInfo.setUrl(graphVo.getUrl());
                graphInfoService.save(graphInfo);
            }
        }
        // 保存属性信息列表
        List<Long> attrValueIds = roomSubmitVo.getAttrValueIds();
        if (!attrValueIds.isEmpty()) {
            for (Long id : attrValueIds) {
                RoomAttrValue roomAttrValue = RoomAttrValue.builder()
                        .roomId(roomSubmitVo.getId()).attrValueId(id).build();
                roomAttrValueService.save(roomAttrValue);
            }
        }
        // 保存配套信息列表
        List<Long> facilityInfoIds = roomSubmitVo.getFacilityInfoIds();
        if (!facilityInfoIds.isEmpty()) {
            for (Long id : facilityInfoIds) {
                RoomFacility roomFacility = RoomFacility.builder()
                        .roomId(roomSubmitVo.getId()).facilityId(id).build();
                roomFacilityService.save(roomFacility);
            }
        }
        // 保存标签信息列表
        List<Long> labelInfoIds = roomSubmitVo.getLabelInfoIds();
        if (!labelInfoIds.isEmpty()) {
            for (Long id : labelInfoIds) {
                RoomLabel roomLabel = RoomLabel.builder()
                        .roomId(roomSubmitVo.getId()).labelId(id).build();
                roomLabelService.save(roomLabel);
            }
        }
        // 保存支付方式列表
        List<Long> paymentTypeIds = roomSubmitVo.getPaymentTypeIds();
        if (!paymentTypeIds.isEmpty()) {
            for (Long id : paymentTypeIds) {
                RoomPaymentType roomPaymentType = RoomPaymentType.builder()
                        .roomId(roomSubmitVo.getId()).paymentTypeId(id).build();
                roomPaymentTypeService.save(roomPaymentType);
            }
        }
        // 保存可选租期列表
        List<Long> leaseTermIds = roomSubmitVo.getLeaseTermIds();
        if (!leaseTermIds.isEmpty()) {
            for (Long id : leaseTermIds) {
                RoomLeaseTerm roomLeaseTerm = RoomLeaseTerm.builder()
                        .roomId(roomSubmitVo.getId()).leaseTermId(id).build();
                roomLeaseTermService.save(roomLeaseTerm);
            }
        }
    }

    @Override
    public IPage<RoomItemVo> pageRoomItemByQuery(IPage<RoomItemVo> page, RoomQueryVo queryVo) {
        return roomInfoMapper.pageRoomItemByQuery(page, queryVo);
    }

    @Override
    public RoomDetailVo getDetailById(Long id) {
        // 先获得基本信息
        RoomInfo roomInfo = roomInfoMapper.selectById(id);
        // 查询所属公寓信息
        ApartmentInfo apartmentInfo = apartmentInfoMapper.selectById(roomInfo.getApartmentId());
        // 获得图片列表
        List<GraphVo> graphVoList = graphInfoMapper.selectListByItemTypeAndId(ItemType.ROOM, id);
        // 获得属性列表
        List<AttrValueVo> attrValueVoList = attrValueMapper.selectListByRoomId(id);
        // 获得配套信息列表
        List<FacilityInfo> facilityInfoList = facilityInfoMapper.selectListByRoomId(id);
        // 获得标签信息列表
        List<LabelInfo> labelInfoList = labelInfoMapper.selectListByRoomId(id);
        // 获得支付方式列表
        List<PaymentType> paymentTypeList = paymentTypeMapper.selectListByRoomId(id);
        // 获得可选租期列表
        List<LeaseTerm> leaseTermList = leaseTermMapper.selectListByRoomId(id);
        // 组装
        RoomDetailVo roomDetailVo = new RoomDetailVo();
        BeanUtils.copyProperties(roomInfo, roomDetailVo);
        roomDetailVo.setApartmentInfo(apartmentInfo);
        roomDetailVo.setGraphVoList(graphVoList);
        roomDetailVo.setAttrValueVoList(attrValueVoList);
        roomDetailVo.setFacilityInfoList(facilityInfoList);
        roomDetailVo.setLabelInfoList(labelInfoList);
        roomDetailVo.setPaymentTypeList(paymentTypeList);
        roomDetailVo.setLeaseTermList(leaseTermList);
        return roomDetailVo;
    }

    @Override
    public void removeRoomById(Long id) {
        // 删除房间基本信息
        roomInfoMapper.deleteById(id);
        // 删除图片列表
        LambdaQueryWrapper<GraphInfo> queryWrapperGraph = new LambdaQueryWrapper<>();
        queryWrapperGraph.eq(GraphInfo::getItemType, ItemType.ROOM);
        queryWrapperGraph.eq(GraphInfo::getItemId, id);
        graphInfoService.remove(queryWrapperGraph);
        // 删除属性信息列表
        LambdaQueryWrapper<RoomAttrValue> queryWrapperAttr = new LambdaQueryWrapper<>();
        queryWrapperAttr.eq(RoomAttrValue::getRoomId, id);
        roomAttrValueService.remove(queryWrapperAttr);
        // 删除配套信息列表
        LambdaQueryWrapper<RoomFacility> queryWrapperFacility = new LambdaQueryWrapper<>();
        queryWrapperFacility.eq(RoomFacility::getRoomId, id);
        roomFacilityService.remove(queryWrapperFacility);
        // 删除标签信息列表
        LambdaQueryWrapper<RoomLabel> queryWrapperLable = new LambdaQueryWrapper<>();
        queryWrapperLable.eq(RoomLabel::getRoomId, id);
        roomLabelService.remove(queryWrapperLable);
        // 删除支付方式列表
        LambdaQueryWrapper<RoomPaymentType> queryWrapperPaymentType = new LambdaQueryWrapper<>();
        queryWrapperPaymentType.eq(RoomPaymentType::getRoomId, id);
        roomPaymentTypeService.remove(queryWrapperPaymentType);
        // 删除可选租期列表
        LambdaQueryWrapper<RoomLeaseTerm> queryWrapperLeaseTerm = new LambdaQueryWrapper<>();
        queryWrapperLeaseTerm.eq(RoomLeaseTerm::getRoomId, id);
        roomLeaseTermService.remove(queryWrapperLeaseTerm);

        // 删除缓存
        String key = RedisConstant.APP_ROOM_PREFIX + id;
        redisTemplate.delete(key);
    }
}




