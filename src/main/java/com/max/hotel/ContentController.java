package com.max.hotel;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** 前台内容接口：房型 / 菜品 / 活动 */
@RestController
@RequestMapping("/api")
public class ContentController {

    private final ContentService content;

    public ContentController(ContentService content) {
        this.content = content;
    }

    @GetMapping("/rooms")
    public List<Room> rooms() {
        return content.listRooms();
    }

    @GetMapping("/dishes")
    public List<Dish> dishes() {
        return content.listDishes();
    }

    @GetMapping("/activities")
    public List<Activity> activities() {
        return content.listActivities();
    }
}
