package Tourmate.accompany.dto;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class MyTourScheduleRequest {
    private List<Long> schedulesId;
}
