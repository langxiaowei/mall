package com.qfedu.stock.service.impl;

import com.qfedu.fmmall.beans.ProductSku;
import com.qfedu.stock.dao.ProductSkuMapper;
import com.qfedu.stock.service.StockUpdateService;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.concurrent.TimeUnit;

@Service
public class StockUpdateServiceImpl implements StockUpdateService {

    @Autowired
    private ProductSkuMapper productSkuMapper;

    @Autowired
    private RedissonClient redissonClient;

    /**
     * ======================
     * 1. 扣库存（下单）
     * ======================
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int updateStock(List<ProductSku> skus) {
        return changeStockWithLock(skus, false);   // false = 减库存
    }

    /**
     * ======================
     * 2. 归还库存（订单关闭）
     * ======================
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int addStock(List<ProductSku> skus) {
        return changeStockWithLock(skus, true);    // true = 加库存
    }

    /**
     * ======================
     * 3. 单 SKU 扣减（压测 / 演示）
     * 保留原行为，只执行减库存
     * ======================
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int reduce(String skuId, int count) {

        String lockKey = "lock:stock:" + skuId;
        RLock lock = redissonClient.getLock(lockKey);

        lock.lock(10, TimeUnit.SECONDS);
        try {
            int rows = productSkuMapper.decrStockByCount(skuId, count);
            if (rows == 0) {
                throw new RuntimeException("库存不足, skuId=" + skuId);
            }
            return 1;
        } finally {
            lock.unlock();
        }
    }

    /**
     * ===================================================================
     * ❗统一的—— 带 Redisson 分布式锁的库存操作执行器
     * @param skus     sku 列表，sku.getStock() 里存的是要操作的数量
     * @param increase true=加库存；false=减库存
     * ===================================================================
     */
    private int changeStockWithLock(List<ProductSku> skus, boolean increase) {
        int result = 1;

        for (ProductSku sku : skus) {

            String skuId = sku.getSkuId();
            Integer count = sku.getStock();   // 这次要加/减多少

            if (skuId == null || count == null || count <= 0) {
                continue;   // 参数异常，跳过或抛异常都行
            }

            String lockKey = "lock:stock:" + skuId;
            RLock lock = redissonClient.getLock(lockKey);

            lock.lock(10, TimeUnit.SECONDS);    // 防止死锁
            try {
                int rows;

                if (increase) {
                    // 加库存
                    rows = productSkuMapper.incrStockByCount(skuId, count);
                    if (rows <= 0) {
                        throw new RuntimeException("归还库存失败, skuId=" + skuId);
                    }
                } else {
                    // 减库存
                    rows = productSkuMapper.decrStockByCount(skuId, count);
                    if (rows == 0) {
                        throw new RuntimeException("库存不足, skuId=" + skuId);
                    }
                }

                result *= rows;

            } finally {
                lock.unlock();
            }
        }

        return result;
    }

}