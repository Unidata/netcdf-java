/*
 * Copyright (c) 2026 University Corporation for Atmospheric Research/Unidata
 * See LICENSE for license information.
 */

package ucar.nc2;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.util.concurrent.atomic.AtomicReference;

public class StringLockerTest {
  @Test
  public void testNonconflicting() throws InterruptedException {
    Thread t = new Thread(() -> {
      StringLocker locker = new StringLocker();
      locker.control("first");
      locker.control("second");
      locker.release("first");
      locker.release("second");
    });
    t.start();
    t.join(500);
    Assertions.assertFalse(t.isAlive());
  }


  @Test
  public void testNonconflictingOtherOrder() throws InterruptedException {
    Thread t = new Thread(() -> {
      StringLocker locker = new StringLocker();
      locker.control("first");
      locker.control("second");
      locker.release("second");
      locker.release("first");
    });
    t.start();
    t.join(500);
    Assertions.assertFalse(t.isAlive());
  }
}
