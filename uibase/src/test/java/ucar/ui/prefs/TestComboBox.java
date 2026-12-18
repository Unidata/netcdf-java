/*
 * Copyright (c) 2019-2026 University Corporation for Atmospheric Research/Unidata
 * See LICENSE for license information.
 */

package ucar.ui.prefs;

import static com.google.common.truth.Truth.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.lenient;
import com.google.common.collect.ImmutableList;
import java.io.IOException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ucar.util.prefs.PreferencesExt;

@ExtendWith(MockitoExtension.class)
public class TestComboBox {
  @Mock
  PreferencesExt prefs;

  private static long lastEvent;

  @BeforeEach
  public void setup() {
    ImmutableList<String> choices = ImmutableList.of("1", "2", "3");
    lenient().when(prefs.getList(any(), any())).thenReturn(choices);
  }

  @Test
  public void testSelection() throws IOException {
    final CC vv = new CC();

    ComboBox<String> cb = new ComboBox<>(prefs);
    cb.addChangeListener(e -> {
      System.out.printf(" event %s %s %d [", e.getActionCommand(), cb.getSelectedItem(), cb.getSelectedIndex());
      for (int i = 0; i < cb.getItemCount(); i++) {
        System.out.printf("%s,", cb.getItemAt(i));
      }
      System.out.printf("]%n");
      cb.addItem((String) cb.getSelectedItem());
      System.out.printf(" -> addItem %s %d [", cb.getSelectedItem(), cb.getSelectedIndex());
      for (int i = 0; i < cb.getItemCount(); i++) {
        System.out.printf("%s,", cb.getItemAt(i));
      }
      System.out.printf("]%n");
      vv.wascalled++;
    });

    assertThat(cb.getItemList()).isEqualTo(ImmutableList.of("1", "2", "3"));
    assertThat(cb.getSelectedObjects()).isEmpty();
    cb.setSelectedItem("2");
    assertThat(vv.wascalled).isEqualTo(1);
    assertThat(cb.getSelectedItem()).isEqualTo("2");
    assertThat(cb.getItemList()).isEqualTo(ImmutableList.of("2", "1", "3"));
  }

  @Test
  public void testAddChangeListener() throws IOException {
    final CC vv = new CC();

    ComboBox<String> cb = new ComboBox<>(null);
    cb.addChangeListener(e -> {
      System.out.printf(" event %s %s %d [", e.getActionCommand(), cb.getSelectedItem(), cb.getSelectedIndex());
      for (int i = 0; i < cb.getItemCount(); i++) {
        System.out.printf("%s,", cb.getItemAt(i));
      }
      System.out.printf("]%n");
      cb.addItem((String) cb.getSelectedItem());
      System.out.printf(" -> addItem %s %d [", cb.getSelectedItem(), cb.getSelectedIndex());
      for (int i = 0; i < cb.getItemCount(); i++) {
        System.out.printf("%s,", cb.getItemAt(i));
      }
      System.out.printf("]%n");
      vv.wascalled++;
    });

    assertThat(vv.wascalled).isEqualTo(0);
    cb.addItem("first");
    assertThat(cb.getSelectedItem()).isEqualTo("first");
    cb.addItem("second");
    assertThat(cb.getSelectedItem()).isEqualTo("second");
    assertThat(vv.wascalled).isEqualTo(2);
    assertThat(cb.getSelectedIndex()).isEqualTo(0);
    System.out.printf("-----setSelectedItem(first)%n");
    cb.setSelectedItem("first");
    assertThat(cb.getSelectedItem()).isEqualTo("first");
    assertThat(vv.wascalled).isEqualTo(3);
    System.out.printf("-----addItem(third)%n");
    cb.addItem("third");
    assertThat(vv.wascalled).isEqualTo(4);
  }

  private class CC {
    int wascalled = 0;
  }

}
