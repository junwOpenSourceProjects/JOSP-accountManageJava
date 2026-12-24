package wo1261931780.JOSPaccountManageJava.service;

import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;
import wo1261931780.JOSPaccountManageJava.entity.SysUser;
import wo1261931780.JOSPaccountManageJava.mapper.SysUserMapper;
import wo1261931780.JOSPaccountManageJava.service.impl.SysUserServiceImpl;

import java.util.Collections;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * 用户服务测试
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("SysUserServiceImpl 测试")
@SuppressWarnings("unchecked")
class SysUserServiceImplTest {

    @Mock
    private SysUserMapper sysUserMapper;

    private SysUserServiceImpl sysUserService;

    @BeforeAll
    static void initTableInfo() {
        TableInfoHelper.initTableInfo(new MapperBuilderAssistant(new MybatisConfiguration(), ""), SysUser.class);
    }

    @BeforeEach
    void setUp() {
        sysUserService = new SysUserServiceImpl();
        ReflectionTestUtils.setField(sysUserService, "baseMapper", sysUserMapper);
    }

    @Test
    @DisplayName("分页查询带用户名和状态条件")
    void page_WithFilters() {
        SysUser user = new SysUser();
        user.setId(1L);
        user.setUsername("alice");
        Page<SysUser> expected = new Page<>(2, 5);
        expected.setRecords(List.of(user));
        when(sysUserMapper.selectPage(any(Page.class), any(LambdaQueryWrapper.class))).thenReturn(expected);

        Page<SysUser> result = sysUserService.page(2, 5, "ali", 1);

        assertSame(expected, result);
        ArgumentCaptor<Page> pageCaptor = ArgumentCaptor.forClass(Page.class);
        ArgumentCaptor<LambdaQueryWrapper<SysUser>> wrapperCaptor = ArgumentCaptor.forClass(LambdaQueryWrapper.class);
        verify(sysUserMapper).selectPage(pageCaptor.capture(), wrapperCaptor.capture());
        assertEquals(2L, pageCaptor.getValue().getCurrent());
        assertEquals(5L, pageCaptor.getValue().getSize());

        String sql = wrapperCaptor.getValue().getSqlSegment();
        assertTrue(sql.contains("username"));
        assertTrue(sql.contains("LIKE"));
        assertTrue(sql.contains("status"));
        Map<String, Object> params = wrapperCaptor.getValue().getParamNameValuePairs();
        assertTrue(params.containsValue("%ali%"));
        assertTrue(params.containsValue(1));
    }

    @Test
    @DisplayName("分页查询无过滤条件不拼接条件")
    void page_WithoutFilters() {
        Page<SysUser> expected = new Page<>(1, 10);
        expected.setRecords(Collections.emptyList());
        when(sysUserMapper.selectPage(any(Page.class), any(LambdaQueryWrapper.class))).thenReturn(expected);

        Page<SysUser> result = sysUserService.page(1, 10, "  ", null);

        assertSame(expected, result);
        ArgumentCaptor<LambdaQueryWrapper<SysUser>> captor = ArgumentCaptor.forClass(LambdaQueryWrapper.class);
        verify(sysUserMapper).selectPage(any(Page.class), captor.capture());
        String sql = captor.getValue().getSqlSegment();
        assertFalse(sql.contains("username"));
        assertFalse(sql.contains("status"));
        assertTrue(sql.toLowerCase().contains("order by"));
    }

    @Test
    @DisplayName("按用户名查询返回用户")
    void getByUsername_ReturnsUser() {
        SysUser user = new SysUser();
        user.setId(7L);
        user.setUsername("bob");
        when(sysUserMapper.selectOne(any(LambdaQueryWrapper.class), anyBoolean())).thenReturn(user);

        SysUser found = sysUserService.getByUsername("bob");

        assertSame(user, found);
        ArgumentCaptor<LambdaQueryWrapper<SysUser>> captor = ArgumentCaptor.forClass(LambdaQueryWrapper.class);
        verify(sysUserMapper).selectOne(captor.capture(), anyBoolean());
        assertTrue(captor.getValue().getSqlSegment().contains("username"));
        assertTrue(captor.getValue().getParamNameValuePairs().containsValue("bob"));
    }

    @Test
    @DisplayName("按用户名查询不存在返回 null")
    void getByUsername_NotFound() {
        when(sysUserMapper.selectOne(any(LambdaQueryWrapper.class), anyBoolean())).thenReturn(null);

        assertNull(sysUserService.getByUsername("nobody"));
    }
}
