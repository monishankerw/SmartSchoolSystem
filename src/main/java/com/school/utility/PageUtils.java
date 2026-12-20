package com.school.utility;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.util.StringUtils;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/** Builds safe {@link Pageable}s from request parameters: page size is capped and sort fields are whitelisted. */
public final class PageUtils {

    public static final int DEFAULT_SIZE = 10;
    public static final int MAX_SIZE = 100;

    private PageUtils() {
    }

    /**
     * @param sort "field,asc" or "field,desc"; ignored unless field is in {@code allowed}
     */
    public static Pageable pageable(int page, int size, String sort, Set<String> allowed, Sort defaultSort) {
        int safePage = Math.max(page, 0);
        int safeSize = size <= 0 ? DEFAULT_SIZE : Math.min(size, MAX_SIZE);
        return PageRequest.of(safePage, safeSize, parseSort(sort, allowed, defaultSort));
    }

    public static Sort parseSort(String sort, Set<String> allowed, Sort defaultSort) {
        if (!StringUtils.hasText(sort)) {
            return defaultSort;
        }
        String[] parts = sort.split(",");
        String field = parts[0].trim();
        if (!allowed.contains(field)) {
            return defaultSort;
        }
        Sort.Direction dir = parts.length > 1 && "desc".equalsIgnoreCase(parts[1].trim())
                ? Sort.Direction.DESC : Sort.Direction.ASC;
        return Sort.by(dir, field);
    }

    /** Blank search strings become null so repository queries can use "(:q is null or ...)". */
    public static String normalize(String q) {
        return StringUtils.hasText(q) ? q.trim() : null;
    }

    /** URL-encoded query string of non-empty filter parameters, used by the pagination tag to keep filters. */
    public static String queryString(Map<String, ?> params) {
        Map<String, Object> filtered = new LinkedHashMap<>();
        params.forEach((k, v) -> {
            if (v != null && StringUtils.hasText(v.toString())) {
                filtered.put(k, v);
            }
        });
        return filtered.entrySet().stream()
                .map(e -> URLEncoder.encode(e.getKey(), StandardCharsets.UTF_8) + "="
                        + URLEncoder.encode(e.getValue().toString(), StandardCharsets.UTF_8))
                .collect(Collectors.joining("&"));
    }
}
