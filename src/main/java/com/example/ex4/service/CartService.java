package com.example.ex4.service;

import com.example.ex4.model.entity.Order;
import com.example.ex4.model.entity.Product;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class CartService {
    @Autowired
    private SessionFactory sessionFactory;
    public void checkout(Long productId, int quantity) {
        Session session = sessionFactory.openSession();
        Transaction tx = null;
        try {
            tx = session.beginTransaction();
            Product product = session.get(Product.class, productId);
            if (product == null) {
                throw new RuntimeException("san pham khong ton tai");
            }

            if (product.getStock() < quantity) {
                throw new RuntimeException("het hang");
            }

            // tru kho
            product.setStock(product.getStock() - quantity);
            session.update(product);

            // tao order pending
            Order order = new Order();
            order.setProductId(productId);
            order.setQuantity(quantity);
            order.setStatus("PENDING");
            order.setExpireTime(LocalDateTime.now().plusSeconds(30));
            session.save(order);
            tx.commit();
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            throw new RuntimeException("Checkout that bai");
        } finally {
            session.close();
        }
    }
}