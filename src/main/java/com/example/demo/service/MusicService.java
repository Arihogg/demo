package com.example.demo.service;

import com.example.demo.mapper.MusicMapper;
import com.example.demo.model.MusicTrack;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** FRAME RADIO 的业务层：目前只负责按编辑顺序返回可播放曲目。 */
@Service
@Transactional(readOnly = true)
public class MusicService {
    private final MusicMapper musicMapper;

    public MusicService(MusicMapper musicMapper) {
        this.musicMapper = musicMapper;
    }

    public List<MusicTrack> getPlaylist() {
        return musicMapper.findActiveTracks();
    }
}
