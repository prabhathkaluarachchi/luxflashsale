package com.luxeretail.flashsale.order;

import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderRepository extends JpaRepository<FlashOrder, Long> {}