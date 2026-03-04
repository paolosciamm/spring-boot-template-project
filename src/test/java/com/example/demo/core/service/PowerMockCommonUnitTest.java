package com.example.demo.core.service;

import com.example.demo.core.adapter.DemoAdapterForTest;
import com.example.demo.core.domain.Post;
import com.example.demo.shared.utils.UtilForTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedConstruction;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

/**
 * Migrated from PowerMock to Mockito 5.x + JUnit 5.
 * Note: Private method mocking/verification is not supported in Mockito.
 * Tests now verify behavior through the public API.
 */
@ExtendWith(MockitoExtension.class)
public class PowerMockCommonUnitTest {

  @InjectMocks private DemoServiceForTest service;

  @Mock private DemoAdapterForTest adapter;

  /**
   * Mock a static method to return a value and verify calls.
   */
  @Test
  void mockStaticMethodReturnTest() {
    String mockedString = "Mocked String";
    try (MockedStatic<UtilForTest> mockedUtil = mockStatic(UtilForTest.class)) {
      mockedUtil.when(() -> UtilForTest.nonVoidStaticMethod(anyString())).thenReturn(mockedString);
      mockedUtil.when(UtilForTest::voidStaticMethod).then(invocation -> null);

      String result = service.feature1("");
      assertEquals(mockedString, result);

      verify(adapter, times(1)).voidMethod(anyString());
      mockedUtil.verify(UtilForTest::voidStaticMethod, times(1));
    }
  }

  /**
   * Mock a static method to throw exception.
   */
  @Test
  void mockStaticMethodThrowExceptionTest() {
    try (MockedStatic<UtilForTest> mockedUtil = mockStatic(UtilForTest.class)) {
      mockedUtil.when(() -> UtilForTest.nonVoidStaticMethod(anyString()))
          .thenThrow(new RuntimeException());
      mockedUtil.when(UtilForTest::voidStaticMethod).then(invocation -> null);

      try {
        service.feature2("");
      } catch (Exception e) {
        mockedUtil.verify(UtilForTest::voidStaticMethod, times(1));
      }
    }
  }

  /**
   * Mock a void static method to throw exception.
   */
  @Test
  void mockVoidStaticMethodThrowExceptionTest() {
    try (MockedStatic<UtilForTest> mockedUtil = mockStatic(UtilForTest.class)) {
      mockedUtil.when(() -> UtilForTest.voidStaticMethod2(anyString()))
          .thenThrow(new NullPointerException());

      try {
        service.feature3("");
      } catch (NullPointerException e) {
        mockedUtil.verify(UtilForTest::voidStaticMethod, never());
      }
    }
  }

  /**
   * Mock a void static method to do nothing.
   */
  @Test
  void mockVoidStaticMethodDoNothingTest() {
    try (MockedStatic<UtilForTest> mockedUtil = mockStatic(UtilForTest.class)) {
      mockedUtil.when(() -> UtilForTest.voidStaticMethod2(anyString())).then(invocation -> null);

      service.feature3("");

      // Verify static method was called
      mockedUtil.verify(() -> UtilForTest.voidStaticMethod2(anyString()), times(1));
    }
  }

  /**
   * Mock construction of new objects (replaces PowerMockito.whenNew).
   */
  @Test
  void mockWhenNewObjectTest() {
    try (MockedConstruction<Post> mockedPost = mockConstruction(Post.class)) {
      service.feature7();

      Post constructed = mockedPost.constructed().get(0);
      verify(constructed, times(1)).setBody(anyString());
    }
  }
}
