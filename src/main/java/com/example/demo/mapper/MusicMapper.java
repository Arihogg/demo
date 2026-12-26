package com.example.demo.mapper;

import com.example.demo.model.MusicTrack;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/** FRAME RADIO 播放列表的 Mapper 接口。 */
@Mapper
public interface MusicMapper {

    /** 只返回启用中的曲目，按编辑设定的播放顺序排列。 */
    List<MusicTrack> findActiveTracks();
}
