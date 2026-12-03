package com.lifecycle.life_cycle;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.mock.web.MockServletContext;
import org.thymeleaf.context.WebContext;
import org.thymeleaf.spring6.SpringTemplateEngine;
import org.thymeleaf.templateresolver.ClassLoaderTemplateResolver;
import org.thymeleaf.web.servlet.JakartaServletWebApplication;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class TemplateRenderingTests {
    private static final Map<String, String> PAGES = Map.of(
            "home/index", "index.html",
            "items/form", "items/new/index.html",
            "items/detail", "items/1/index.html",
            "history/index", "history/index.html",
            "parts/index", "parts/index.html",
            "dashboard/index", "dashboard/index.html",
            "member/my-page", "my-page/index.html"
    );

    private String render(String template, Map<String, Object> variables) {
        var resolver = new ClassLoaderTemplateResolver();
        resolver.setPrefix("templates/");
        resolver.setSuffix(".html");
        resolver.setCharacterEncoding("UTF-8");
        resolver.setTemplateMode("HTML");
        var engine = new SpringTemplateEngine();
        engine.setTemplateResolver(resolver);
        var servletContext = new MockServletContext();
        var request = new MockHttpServletRequest(servletContext);
        request.setContextPath("");
        var exchange = JakartaServletWebApplication.buildApplication(servletContext)
                .buildExchange(request, new MockHttpServletResponse());
        return engine.process(template, new WebContext(exchange, Locale.KOREAN, variables));
    }

    @Test
    void everyPageRendersInsideCommonLayout() throws Exception {
        for (var page : PAGES.entrySet()) {
            var html = render(page.getKey(), Map.of());
            assertTrue(html.contains("id=\"app-sidebar\""), page.getKey());
            assertTrue(html.contains("id=\"main-content\""), page.getKey());
            assertTrue(html.contains("/css/common/layout.css"), page.getKey());
            assertFalse(html.contains("th:replace="), page.getKey());
            assertEquals(1, html.split("<!DOCTYPE html>", -1).length - 1, page.getKey());
            var previewRoot = System.getenv("UI_PREVIEW_DIR");
            if (previewRoot != null) {
                var output = Path.of(previewRoot).resolve(page.getValue());
                Files.createDirectories(output.getParent());
                Files.writeString(output, html);
            }
        }
    }

    @Test
    void accountPagesRenderWithPublicNavigationAndPostForms() throws Exception {
        var pages = Map.of("home/login", "login", "member/find-id", "find-id",
                "member/find-password", "find-password", "member/signup", "signup");
        for (var page : pages.entrySet()) {
            var html = render(page.getKey(), Map.of());
            assertTrue(html.contains("id=\"main-content\""), page.getKey());
            assertTrue(html.contains("/css/pages/auth.css"), page.getKey());
            assertTrue(html.contains("method=\"post\" action=\"/" + page.getValue() + "\""), page.getKey());
            assertFalse(html.contains("id=\"app-sidebar\""), page.getKey());
            assertFalse(html.contains("th:replace="), page.getKey());
            assertEquals(1, html.split("<!DOCTYPE html>", -1).length - 1, page.getKey());
            var previewRoot = System.getenv("UI_PREVIEW_DIR");
            if (previewRoot != null) {
                var output = Path.of(previewRoot).resolve(page.getValue() + "/index.html");
                Files.createDirectories(output.getParent());
                Files.writeString(output, html);
            }
        }
        var signup = render("member/signup", Map.of());
        assertTrue(signup.contains("autocomplete=\"new-password\""));
        assertTrue(signup.contains("name=\"passwordConfirm\""));
        var error = render("member/find-id", Map.of("errorMessage", "<script>bad</script>"));
        assertTrue(error.contains("&lt;script&gt;bad&lt;/script&gt;"));
        assertFalse(error.contains("<script>bad</script>"));
    }

    @Test
    void homeRendersControllerDataAndEscapesUserContent() {
        var item = Map.<String, Object>of("id", "7", "category", "자동차", "name", "<script>alert(1)</script>",
                "location", "차고", "part", "타이어", "status", "관리 중", "days", "D-30", "progress", 40, "usage", "사용 중");
        var html = render("home/index", Map.of("items", List.of(item), "previewData", false,
                "managedCount", 1, "dueCount", 0, "upcomingCount", 0));
        assertTrue(html.contains("&lt;script&gt;alert(1)&lt;/script&gt;"));
        assertFalse(html.contains("<script>alert(1)</script>"));
        assertTrue(html.contains("/items/7"));
        assertFalse(html.contains("올 뉴 쏘렌토</a>"));
    }

    @Test
    void emptyCollectionsRenderWithoutExampleRecords() {
        assertFalse(render("home/index", Map.of("items", List.of())).contains("올 뉴 쏘렌토</a>"));
        assertFalse(render("history/index", Map.of("histories", List.of())).contains("data-cost=\"65000\""));
        assertFalse(render("parts/index", Map.of("partGroups", List.of())).contains("올 뉴 쏘렌토"));
    }

    @Test
    void populatedHistoryAndPartsRender() {
        var record = Map.<String, Object>of("date", "2026-12-01", "category", "자전거", "cost", 25000,
                "partName", "체인", "itemName", "출퇴근 자전거", "memo", "직접 교체");
        assertTrue(render("history/index", Map.of("histories", List.of(record))).contains("25,000원"));
        var part = Map.of("name", "체인", "cycleLabel", "3,000km", "lastReplacedAt", "2026-12-01",
                "progress", 10, "status", "normal", "statusLabel", "관리 중");
        var group = Map.of("id", 8, "name", "출퇴근 자전거", "category", "자전거", "parts", List.of(part));
        assertTrue(render("parts/index", Map.of("partGroups", List.of(group))).contains("출퇴근 자전거"));
    }

    @Test
    void dashboardDetailAndScheduleAcceptRealAndEmptyData() {
        var costs = List.of(Map.of("month", "1월", "amount", 25000, "percent", 100));
        var dashboard = render("dashboard/index", Map.of("monthlyCosts", costs,
                "dashboardItems", List.of(), "recentActivity", List.of(), "memberName", ""));
        assertTrue(dashboard.contains("25,000원"));
        assertFalse(dashboard.contains("올 뉴 쏘렌토"));
        var detail = render("items/detail", Map.of("itemId", 10, "itemName", "책상",
                "itemParts", List.of(), "editHistory", List.of()));
        assertFalse(detail.contains("엔진오일 및 필터"));
        assertTrue(detail.contains("등록된 소모품이 없습니다."));
        var home = render("home/index", Map.of("items", List.of(), "upcomingCare", List.of()));
        assertFalse(home.contains("정수기 필터 교체</strong>"));
        var history = render("history/index", Map.of("openRecordDialog", true));
        assertTrue(history.contains("data-open=\"true\""));
        assertTrue(history.contains("<option value=\"자동차\">자동차</option>"));
    }
}
