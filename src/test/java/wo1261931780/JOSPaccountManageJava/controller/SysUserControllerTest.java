package wo1261931780.JOSPaccountManageJava.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import wo1261931780.JOSPaccountManageJava.entity.SysUser;
import wo1261931780.JOSPaccountManageJava.service.SysUserService;

import java.util.List;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * 用户管理控制器测试
 */
@WebMvcTest(SysUserController.class)
@AutoConfigureMockMvc(addFilters = false)
class SysUserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private SysUserService sysUserService;

    @Test
    void page_ReturnsPagedRecords() throws Exception {
        SysUser user = new SysUser();
        user.setId(1L);
        user.setUsername("alice");
        user.setStatus(1);
        Page<SysUser> page = new Page<>(1, 10);
        page.setRecords(List.of(user));
        page.setTotal(1);
        when(sysUserService.page(1, 10, "ali", 1)).thenReturn(page);

        mockMvc.perform(get("/api/user/page")
                        .param("page", "1")
                        .param("limit", "10")
                        .param("username", "ali")
                        .param("status", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.total").value(1))
                .andExpect(jsonPath("$.data.records[0].id").value(1))
                .andExpect(jsonPath("$.data.records[0].username").value("alice"));
    }

    @Test
    void page_UsesDefaultPaging() throws Exception {
        Page<SysUser> page = new Page<>(1, 10);
        page.setRecords(List.of());
        when(sysUserService.page(1, 10, null, null)).thenReturn(page);

        mockMvc.perform(get("/api/user/page"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.records").isArray());
    }

    @Test
    void getById_ReturnsUser() throws Exception {
        SysUser user = new SysUser();
        user.setId(5L);
        user.setUsername("bob");
        when(sysUserService.getById(5L)).thenReturn(user);

        mockMvc.perform(get("/api/user/5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.id").value(5))
                .andExpect(jsonPath("$.data.username").value("bob"));
    }

    @Test
    void save_Success() throws Exception {
        when(sysUserService.save(any(SysUser.class))).thenReturn(true);

        mockMvc.perform(post("/api/user")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"alice\",\"password\":\"pwd\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.message").value("新增成功"));
    }

    @Test
    void save_Failure() throws Exception {
        when(sysUserService.save(any(SysUser.class))).thenReturn(false);

        mockMvc.perform(post("/api/user")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"alice\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(500))
                .andExpect(jsonPath("$.message").value("新增失败"));
    }

    @Test
    void update_SuccessAndFailure() throws Exception {
        when(sysUserService.updateById(any(SysUser.class))).thenReturn(true);

        mockMvc.perform(put("/api/user")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"id\":1,\"username\":\"alice\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.message").value("更新成功"));

        when(sysUserService.updateById(any(SysUser.class))).thenReturn(false);

        mockMvc.perform(put("/api/user")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"id\":2,\"username\":\"bob\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(500))
                .andExpect(jsonPath("$.message").value("更新失败"));
    }

    @Test
    void delete_Success() throws Exception {
        when(sysUserService.removeById(3L)).thenReturn(true);

        mockMvc.perform(delete("/api/user/3"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.message").value("删除成功"));
    }

    @Test
    void deleteBatch_RemovesEachId() throws Exception {
        mockMvc.perform(delete("/api/user/batch")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("[1,2,3]"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.message").value("批量删除成功"));

        verify(sysUserService, times(1)).removeById(1L);
        verify(sysUserService, times(1)).removeById(2L);
        verify(sysUserService, times(1)).removeById(3L);
    }

    @Test
    void exception_HandledByGlobalExceptionHandler() throws Exception {
        when(sysUserService.getById(1L)).thenThrow(new RuntimeException("boom"));

        mockMvc.perform(get("/api/user/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(500))
                .andExpect(jsonPath("$.message").value(containsString("boom")));
    }
}
