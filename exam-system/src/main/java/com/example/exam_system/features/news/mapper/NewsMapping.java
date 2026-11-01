package com.example.exam_system.features.news.mapper;

import com.example.exam_system.features.news.dto.request.CreateNewsDetailRequest;
import com.example.exam_system.features.news.dto.request.CreateNewsRequest;
import com.example.exam_system.features.news.dto.request.UpdateNewsDetailRequest;
import com.example.exam_system.features.news.dto.request.UpdateNewsRequest;
import com.example.exam_system.features.news.entity.News;
import com.example.exam_system.features.news.entity.NewsDetail;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

@Mapper(componentModel = "spring", nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface NewsMapping {
    @Mapping(target = "image", ignore = true)
    @Mapping(target = "instructor", ignore = true)
    News toNews(CreateNewsRequest news);
    NewsDetail toNewsDetail(CreateNewsDetailRequest request);

    // Mapping to Update
    @Mapping(target = "instructor", source = "instructorId", ignore = true)
    @Mapping(target = "detail", source = "newDetail", ignore = true)
    void mappingNews (@MappingTarget News news, UpdateNewsRequest request);

    void mappingDetail(@MappingTarget NewsDetail detail,UpdateNewsDetailRequest request);

    @Mapping(target = "id", ignore = true)
    NewsDetail toNewsDetailCreate(UpdateNewsDetailRequest request);

}
