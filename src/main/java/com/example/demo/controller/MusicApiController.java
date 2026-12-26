package com.example.demo.controller;

import com.example.demo.dto.ApiResponse;
import com.example.demo.model.MusicTrack;
import com.example.demo.service.MusicService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * FRAME RADIO 的 JSON 接口。
 * 播放器只请求一次这个列表，随后换页都由常驻播放器自己切歌，不再重复请求。
 */
@RestController
@RequestMapping("/api/v1/music")
public class MusicApiController {
    private final MusicService musicService;

    public MusicApiController(MusicService musicService) {
        this.musicService = musicService;
    }

    @GetMapping("/tracks")
    public ApiResponse<List<MusicTrack>> tracks() {
        return ApiResponse.ok(musicService.getPlaylist());
    }
}
