package com.example.ex4.scheduler;

import com.example.ex4.model.entity.Order;
import com.example.ex4.model.entity.Product;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

@Component
public class OrderScheduler {
    @Autowired
    private SessionFactory sessionFactory;
    @Scheduled(fixedRate = 60000)
    public void releaseExpiredOrders() {
        System.out.println("Scheduler chay...");

        Session session = sessionFactory.openSession();
        Transaction tx = null;
        try {
            tx = session.beginTransaction();
            List<Order> orders = session.createQuery(
                            "FROM Order WHERE status = 'PENDING' AND expireTime < :now",
                            Order.class
                    ).setParameter("now", LocalDateTime.now())
                    .list();

            if (orders.isEmpty()) {
                System.out.println("khong co order het han");
            }

            for (Order order : orders) {
                Product product = session.get(Product.class, order.getProductId());
                if (product != null) {
                    product.setStock(product.getStock() + order.getQuantity());
                    session.update(product);
                } else {
                    System.out.println("Product khong ton tai");
                }
                order.setStatus("CANCELLED");
                session.update(order);
            }
            tx.commit();

        } catch (Exception e) {
            if (tx != null) tx.rollback();
            System.out.println("Loi scheduler: " + e.getMessage());
        } finally {
            session.close();
        }
    }
}
