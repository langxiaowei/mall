package com.qfedu.fmmall.config;

public class test {
//    @Transactional
//    public Map<String, String> addOrder(String cids, Orders order) throws SQLException {
//        logger.info("add order begin...");
//        Map<String, String> map = null;
//
//        // 1. 检验库存：根据 cids 查询当前订单中关联的购物车记录详情（包括库存）
//        String[] arr = cids.split(",");
//        List<Integer> cidsList = new ArrayList<>();
//        for (String s : arr) {
//            cidsList.add(Integer.parseInt(s));
//        }
//
//        // 根据用户在购物车列表中选择的购物车记录 id 查询对应的购物车记录
//        List<ShoppingCartVO> list = shoppingCartMapper.selectShopcartByCids(cidsList);
//
//        // 从购物车信息中获取要购买的 skuId（商品ID），以 skuId 为 key 写到 Redis
//        boolean isLock = true;
//        String[] skuIds = new String[list.size()];
//
//        for (int i = 0; i < list.size(); i++) {
//            String skuId = list.get(i).getSkuId();
//            // 记录已锁定的商品 ID
//            Boolean ifAbsent = stringRedisTemplate.boundValueOps(skuId).setIfAbsent("fmmall");
//            if (ifAbsent) {
//                skuIds[i] = skuId;
//            }
//            isLock = isLock && ifAbsent;
//        }
//
//        // 如果 isLock 为 true，表示加锁成功
//        if (isLock) {
//            try {
//                // 1. 比较库存：第一次查询购物车记录后，在加锁成功前，可能被其他线程修改库存
//                List<ShoppingCartVO> scList = shoppingCartMapper.selectShopcartByCids(cidsList);
//                boolean f = true;
//                String untitled = "";
//
//                for (ShoppingCartVO sc : scList) {
//                    if (Integer.parseInt(sc.getCartNum()) > sc.getSkuStock()) {
//                        f = false;
//                    }
//                    untitled += sc.getProductName() + ",";
//                }
//
//                if (f) {
//                    // 2. 添加订单
//                    // 3. 保存快照
//                    // 4. 修改库存
//                    // 5. 删除购物车
//                    map = new HashMap<>();
//                    map.put("orderId", order.getOrderId());
//                    map.put("productNames", untitled);
//                    logger.info("add order finished...");
//                }
//            } catch (Exception e) {
//                e.printStackTrace();
//            } finally {
//                // 释放锁
//                for (String skuId : skuIds) {
//                    if (skuId != null && !"".equals(skuId)) {
//                        stringRedisTemplate.delete(skuId);
//                    }
//                }
//            }
//            return map;
//        } else {
//            // 表示加锁失败，订单添加失败
//            // 当加锁失败时，可能对部分商品已加锁，要释放这些锁
//            for (String skuId : skuIds) {
//                if (skuId != null && !"".equals(skuId)) {
//                    stringRedisTemplate.delete(skuId);
//                }
//            }
//            return null;
//        }
//    }

}
