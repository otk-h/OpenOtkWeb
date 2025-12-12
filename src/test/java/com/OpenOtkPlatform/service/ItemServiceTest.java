package com.OpenOtkPlatform.service;

import com.OpenOtkPlatform.domain.Item;
import com.OpenOtkPlatform.repository.ItemRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

/**
 * ItemService单元测试
 * 重点测试库存管理功能（reduceStock和increaseStock方法）
 * 目标：测试用例达到10条以上，覆盖率达到80%以上
 */
@ExtendWith(MockitoExtension.class)
class ItemServiceTest {
    
    @Mock
    private ItemRepository itemRepository;
    
    @InjectMocks
    private ItemService itemService;
    
    private Item testItem;
    
    @BeforeEach
    void setUp() {
        testItem = new Item("Test Item", "Test Description", 99.99, 1L, 100);
        testItem.setId(1L);
        testItem.setAvailable(true);
    }
    
    @Test
    @DisplayName("测试减少库存 - 成功减少")
    void testReduceStock_Success() {
        // 模拟商品存在且有足够库存
        when(itemRepository.findById(1L)).thenReturn(Optional.of(testItem));
        when(itemRepository.save(any(Item.class))).thenReturn(testItem);
        
        boolean result = itemService.reduceStock(1L, 10);
        
        assertThat(result).isTrue();
        verify(itemRepository).findById(1L);
        verify(itemRepository).save(any(Item.class));
    }
    
    @Test
    @DisplayName("测试减少库存 - 库存不足")
    void testReduceStock_InsufficientStock() {
        // 模拟商品存在但库存不足
        when(itemRepository.findById(1L)).thenReturn(Optional.of(testItem));
        
        boolean result = itemService.reduceStock(1L, 150);
        
        assertThat(result).isFalse();
        verify(itemRepository).findById(1L);
        verify(itemRepository, never()).save(any(Item.class));
    }
    
    @Test
    @DisplayName("测试减少库存 - 商品不存在")
    void testReduceStock_ItemNotFound() {
        // 模拟商品不存在
        when(itemRepository.findById(999L)).thenReturn(Optional.empty());
        
        boolean result = itemService.reduceStock(999L, 10);
        
        assertThat(result).isFalse();
        verify(itemRepository).findById(999L);
        verify(itemRepository, never()).save(any(Item.class));
    }
    
    @Test
    @DisplayName("测试减少库存 - 商品不可用")
    void testReduceStock_ItemNotAvailable() {
        // 模拟商品存在但不可用
        testItem.setStock(0);
        testItem.setAvailable(false);
        when(itemRepository.findById(1L)).thenReturn(Optional.of(testItem));
        
        boolean result = itemService.reduceStock(1L, 10);
        
        assertThat(result).isFalse();
        verify(itemRepository).findById(1L);
        verify(itemRepository, never()).save(any(Item.class));
    }
    
    @Test
    @DisplayName("测试减少库存 - 数量为负数")
    void testReduceStock_NegativeQuantity() {
        boolean result = itemService.reduceStock(1L, -5);
        
        assertThat(result).isFalse();
        verify(itemRepository, never()).findById(anyLong());
        verify(itemRepository, never()).save(any(Item.class));
    }
    
    @Test
    @DisplayName("测试减少库存 - 数量为零")
    void testReduceStock_ZeroQuantity() {
        boolean result = itemService.reduceStock(1L, 0);
        
        assertThat(result).isFalse();
        verify(itemRepository, never()).findById(anyLong());
        verify(itemRepository, never()).save(any(Item.class));
    }
    
    @Test
    @DisplayName("测试减少库存 - 商品ID为null")
    void testReduceStock_NullItemId() {
        boolean result = itemService.reduceStock(null, 10);
        
        assertThat(result).isFalse();
        verify(itemRepository, never()).findById(anyLong());
        verify(itemRepository, never()).save(any(Item.class));
    }
    
    @Test
    @DisplayName("测试减少库存 - 数量为null")
    void testReduceStock_NullQuantity() {
        boolean result = itemService.reduceStock(1L, null);
        
        assertThat(result).isFalse();
        verify(itemRepository, never()).findById(anyLong());
        verify(itemRepository, never()).save(any(Item.class));
    }
    
    @Test
    @DisplayName("测试减少库存 - 数据库异常")
    void testReduceStock_DatabaseException() {
        // 模拟商品存在且有足够库存，但保存时抛出异常
        when(itemRepository.findById(1L)).thenReturn(Optional.of(testItem));
        when(itemRepository.save(any(Item.class))).thenThrow(new RuntimeException("Database error"));
        
        boolean result = itemService.reduceStock(1L, 10);
        
        assertThat(result).isFalse();
        verify(itemRepository).findById(1L);
        verify(itemRepository).save(any(Item.class));
    }
    
    @Test
    @DisplayName("测试减少库存 - 库存状态更新验证")
    void testReduceStock_StockStatusUpdate() {
        // 模拟商品存在且有足够库存
        when(itemRepository.findById(1L)).thenReturn(Optional.of(testItem));
        
        // 使用数组捕获保存的商品
        final Item[] savedItemHolder = new Item[1];
        when(itemRepository.save(any(Item.class))).thenAnswer(invocation -> {
            Item savedItem = invocation.getArgument(0);
            savedItemHolder[0] = savedItem;
            return savedItem;
        });
        
        boolean result = itemService.reduceStock(1L, 100); // 减少所有库存
        
        assertThat(result).isTrue();
        assertThat(savedItemHolder[0]).isNotNull();
        assertThat(savedItemHolder[0].getStock()).isEqualTo(0);
        assertThat(savedItemHolder[0].getAvailable()).isFalse();
        
        verify(itemRepository).findById(1L);
        verify(itemRepository).save(any(Item.class));
    }
    
    @Test
    @DisplayName("测试增加库存 - 成功增加")
    void testIncreaseStock_Success() {
        // 模拟商品存在
        when(itemRepository.findById(1L)).thenReturn(Optional.of(testItem));
        when(itemRepository.save(any(Item.class))).thenReturn(testItem);
        
        boolean result = itemService.increaseStock(1L, 50);
        
        assertThat(result).isTrue();
        verify(itemRepository).findById(1L);
        verify(itemRepository).save(any(Item.class));
    }
    
    @Test
    @DisplayName("测试增加库存 - 商品不存在")
    void testIncreaseStock_ItemNotFound() {
        // 模拟商品不存在
        when(itemRepository.findById(999L)).thenReturn(Optional.empty());
        
        boolean result = itemService.increaseStock(999L, 50);
        
        assertThat(result).isFalse();
        verify(itemRepository).findById(999L);
        verify(itemRepository, never()).save(any(Item.class));
    }
    
    @Test
    @DisplayName("测试增加库存 - 数量为负数")
    void testIncreaseStock_NegativeQuantity() {
        boolean result = itemService.increaseStock(1L, -10);
        
        assertThat(result).isFalse();
        verify(itemRepository, never()).findById(anyLong());
        verify(itemRepository, never()).save(any(Item.class));
    }
    
    @Test
    @DisplayName("测试增加库存 - 数量为零")
    void testIncreaseStock_ZeroQuantity() {
        boolean result = itemService.increaseStock(1L, 0);
        
        assertThat(result).isFalse();
        verify(itemRepository, never()).findById(anyLong());
        verify(itemRepository, never()).save(any(Item.class));
    }
    
    @Test
    @DisplayName("测试增加库存 - 商品ID为null")
    void testIncreaseStock_NullItemId() {
        boolean result = itemService.increaseStock(null, 10);
        
        assertThat(result).isFalse();
        verify(itemRepository, never()).findById(anyLong());
        verify(itemRepository, never()).save(any(Item.class));
    }
    
    @Test
    @DisplayName("测试增加库存 - 数量为null")
    void testIncreaseStock_NullQuantity() {
        boolean result = itemService.increaseStock(1L, null);
        
        assertThat(result).isFalse();
        verify(itemRepository, never()).findById(anyLong());
        verify(itemRepository, never()).save(any(Item.class));
    }
    
    @Test
    @DisplayName("测试增加库存 - 数据库异常")
    void testIncreaseStock_DatabaseException() {
        // 模拟商品存在，但保存时抛出异常
        when(itemRepository.findById(1L)).thenReturn(Optional.of(testItem));
        when(itemRepository.save(any(Item.class))).thenThrow(new RuntimeException("Database error"));
        
        boolean result = itemService.increaseStock(1L, 50);
        
        assertThat(result).isFalse();
        verify(itemRepository).findById(1L);
        verify(itemRepository).save(any(Item.class));
    }
    
    @Test
    @DisplayName("测试增加库存 - 库存状态更新验证")
    void testIncreaseStock_StockStatusUpdate() {
        // 模拟商品存在但库存为0
        testItem.setStock(0);
        testItem.setAvailable(false);
        when(itemRepository.findById(1L)).thenReturn(Optional.of(testItem));
        
        // 使用数组捕获保存的商品
        final Item[] savedItemHolder = new Item[1];
        when(itemRepository.save(any(Item.class))).thenAnswer(invocation -> {
            Item savedItem = invocation.getArgument(0);
            savedItemHolder[0] = savedItem;
            return savedItem;
        });
        
        boolean result = itemService.increaseStock(1L, 50);
        
        assertThat(result).isTrue();
        assertThat(savedItemHolder[0]).isNotNull();
        assertThat(savedItemHolder[0].getStock()).isEqualTo(50);
        assertThat(savedItemHolder[0].getAvailable()).isTrue();
        
        verify(itemRepository).findById(1L);
        verify(itemRepository).save(any(Item.class));
    }
    
    @Test
    @DisplayName("测试检查商品可用性 - 商品可用")
    void testIsItemAvailable_ItemAvailable() {
        // 模拟商品存在且可用
        when(itemRepository.findById(1L)).thenReturn(Optional.of(testItem));
        
        boolean result = itemService.isItemAvailable(1L);
        
        assertThat(result).isTrue();
        verify(itemRepository).findById(1L);
    }
    
    @Test
    @DisplayName("测试检查商品可用性 - 商品不可用")
    void testIsItemAvailable_ItemNotAvailable() {
        // 模拟商品存在但不可用
        testItem.setStock(0);
        testItem.setAvailable(false);
        when(itemRepository.findById(1L)).thenReturn(Optional.of(testItem));
        
        boolean result = itemService.isItemAvailable(1L);
        
        assertThat(result).isFalse();
        verify(itemRepository).findById(1L);
    }
    
    @Test
    @DisplayName("测试检查商品可用性 - 商品不存在")
    void testIsItemAvailable_ItemNotFound() {
        // 模拟商品不存在
        when(itemRepository.findById(999L)).thenReturn(Optional.empty());
        
        boolean result = itemService.isItemAvailable(999L);
        
        assertThat(result).isFalse();
        verify(itemRepository).findById(999L);
    }
    
    @Test
    @DisplayName("测试检查商品可用性 - 商品ID为null")
    void testIsItemAvailable_NullItemId() {
        boolean result = itemService.isItemAvailable(null);
        
        assertThat(result).isFalse();
        verify(itemRepository, never()).findById(anyLong());
    }
    
    @Test
    @DisplayName("测试检查商品可用性 - 商品ID为负数")
    void testIsItemAvailable_NegativeItemId() {
        boolean result = itemService.isItemAvailable(-1L);
        
        assertThat(result).isFalse();
        verify(itemRepository, never()).findById(anyLong());
    }
}
