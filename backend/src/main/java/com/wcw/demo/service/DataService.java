package com.wcw.demo.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.wcw.demo.mapper.CameraMapper;
import com.wcw.demo.mapper.TrafficCountsMapper;
import com.wcw.demo.model.Camera;
import com.wcw.demo.model.TrafficCounts;
import com.wcw.demo.model.dto.CameraDto;
import com.wcw.demo.model.dto.TrafficCountsDto;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class DataService {
    private final CameraMapper cameraMapper;
    private final TrafficCountsMapper trafficCountsMapper;
    private final PythonService pythonService;

    public DataService(CameraMapper cameraMapper,
                       TrafficCountsMapper trafficCountsMapper,
                       PythonService pythonService) {
        this.cameraMapper = cameraMapper;
        this.trafficCountsMapper = trafficCountsMapper;
        this.pythonService = pythonService;
    }

    @Transactional
    public int uploadTrafficCountsBatch(MultipartFile[] files) throws Exception {
        int sum = 0;
        for (MultipartFile file : files){
            System.out.println("file upload now: " + file.getOriginalFilename());
            sum += uploadTrafficCounts(file);
            System.out.println("uploadTrafficCounts: " + sum);
        }
        return sum;
    }

    @Transactional
    public int uploadTrafficCounts(MultipartFile file) throws Exception {
        Path tmp = Files.createTempFile("traffic-counts", ".json");
        file.transferTo(tmp);
        List<TrafficCountsDto> list = pythonService.process("traffic-counts", tmp, new TypeReference<>() {});
        for (TrafficCountsDto trafficCountsDto : list) {
            Camera camera = cameraMapper.findByName(trafficCountsDto.getCameraName()+"-"+trafficCountsDto.getSide());
            if (camera == null) {
                throw new RuntimeException("找不到匹配的摄像头");
                // 若摄像头还不存在，先插入一个占位
                // camera = new Camera(trafficCountsDto.getCameraName(), 0.0, 0.0, "North", "inbound");
                // cameraMapper.insert(camera);
            }
            trafficCountsMapper.insert(
                    new TrafficCounts(
                            camera.getId(),
                            trafficCountsDto.getTs(),
                            trafficCountsDto.getSide(),
                            trafficCountsDto.getCnt()
                    )
            );
        }
        return list.size();
    }

    @Transactional
    public List<TrafficCounts> downloadTrafficCounts() throws Exception {
        return trafficCountsMapper.findAll();
    }

    @Transactional
    // public ObjectNode downloadTrafficCountsByOptions(LocalDateTime start, LocalDateTime end, String loc) throws Exception {
    public List<TrafficCounts> downloadTrafficCountsByOptions(LocalDateTime start, LocalDateTime end, String loc) throws Exception {

        List<TrafficCounts> trafficCountsList = new ArrayList<>();
        if (loc != null) {
            String loc_inbound = loc + "-inbound";
            String loc_outbound = loc + "-outbound";
            trafficCountsList.addAll(trafficCountsMapper.findByOptions(start, end, loc_inbound));
            trafficCountsList.addAll(trafficCountsMapper.findByOptions(start, end, loc_outbound));
        }else{
            trafficCountsList = trafficCountsMapper.findByOptions(start, end, loc);
        }

        return trafficCountsList;

//        // 按地点名分组
//        Map<String, List<TrafficCounts>> byLocation = trafficCountsList.stream().collect(Collectors.groupingBy(tc -> tc.getCameraName().split("-")[0]));
//
//        ObjectNode root = new ObjectMapper().createObjectNode();
//        byLocation.forEach((location, trafficCounts) -> {
//            // 先按分钟分组（文件名）
//            Map<String, List<TrafficCounts>> byMinute = trafficCounts.stream()
//                    .collect(Collectors.groupingBy(tc -> {
//                        LocalDateTime t = tc.getTs();
//                        return String.format("%d-%d-%d-%d-%d.jpg", t.getYear(), t.getMonthValue(), t.getDayOfMonth(), t.getHour(), t.getMinute());
//                    }));
//
//            ObjectNode locNode = root.putObject(location);
//
//            byMinute.forEach((fileName, minuteList) -> {
//                // 把同分钟里 驶入、驶出两条记录合并
//                int inbound = 0, outbound = 0;
//                LocalDateTime anyTs = null;
//
//                for (TrafficCounts tc : minuteList) {
//                    anyTs = tc.getTs();
//                    if ("inbound".equalsIgnoreCase(tc.getSide())) {
//                        inbound = tc.getVehicleCnt();
//                    } else if ("outbound".equalsIgnoreCase(tc.getSide())) {
//                        outbound = tc.getVehicleCnt();
//                    }
//                }
//
//                ObjectNode entry = locNode.putObject(fileName);
//                entry.put("inbound", inbound);
//                entry.put("outbound", outbound);
//
//                ArrayNode tsArr = entry.putArray("timestamp");
//                tsArr.add(anyTs.getHour());
//                tsArr.add(anyTs.getMinute());
//            });
//        });
//
//        // return trafficCountsMapper.findBetweenDatetime(start, end);
//        return root;
    }

    @Transactional
    public int uploadCamera(MultipartFile file) throws Exception {
        Path tmp = Files.createTempFile("graph", ".json");
        file.transferTo(tmp);
        List<CameraDto> list = pythonService.process("camera", tmp, new TypeReference<>() {});
        for (CameraDto cameraDto : list) {

            // System.out.println(cameraDto.toString());

            cameraMapper.insert(
                    new Camera(
                            cameraDto.getName(),
                            cameraDto.getLatitude(),
                            cameraDto.getLongitude(),
                            cameraDto.getDirection(),
                            cameraDto.getSide()
                    )
            );
        }
        return list.size();
    }
}
