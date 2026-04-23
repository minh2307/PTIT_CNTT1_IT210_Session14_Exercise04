package com.example.ss14ex04.service;

import com.example.ss14ex04.model.Order;
import com.example.ss14ex04.model.Product;
import lombok.RequiredArgsConstructor;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@Transactional
@RequiredArgsConstructor
public class OrderService {

    private final SessionFactory sessionFactory;

    public String checkout(Long userId, Long productId, int quantity) {

        try (Session session = sessionFactory.getCurrentSession()) {


            Product p = session.get(Product.class, productId);

            if (p == null) return "Sản phẩm không tồn tại";

            if (p.getStock() < quantity) return "Hết hàng";

            // trừ kho
            p.setStock(p.getStock() - quantity);
            session.update(p);

            // tạo order
            Order o = new Order();
            o.setUserId(userId);
            o.setProductId(productId);
            o.setQuantity(quantity);
            o.setStatus("PENDING");
            o.setExpireTime(LocalDateTime.now().plusMinutes(15));

            session.save(o);

            return "Đã giữ hàng 15 phút";

        } catch (Exception e) {
            return "Hệ thống bận";
        }
    }
}