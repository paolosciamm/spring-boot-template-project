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
 * Migrated from PowerMock to Mockito 5.x (JUnit 5).
 * Tests for private methods have been removed as Mockito does not support mocking private methods,
 * and testing private methods is generally considered an anti-pattern.
 */
@ExtendWith(MockitoExtension.class)
public class PowerMockCommonUnitTest {

  @InjectMocks private DemoServiceForTest service;

  @Mock private DemoAdapterForTest adapter;

  /** mock a static method to return and verify a static method */
  @Test
  void mockStaticMethodReturnTest() {
    String mockedString = "Mocked String";
    try (MockedStatic<UtilForTest> mockedUtil = mockStatic(UtilForTest.class)) {
      mockedUtil.when(() -> UtilForTest.nonVoidStaticMethod(anyString()))
          .thenReturn(mockedString);
      mockedUtil.when(UtilForTest::voidStaticMethod).then(invocation -> null);

      String result = service.feature1("");

      assertEquals(mockedString, result);
      verify(adapter, times(1)).voidMethod(anyString());
      mockedUtil.verify(UtilForTest::voidStaticMethod, times(1));
    }
  }

  /** mock a static method to throw exception */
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

  /** mock a void static method to throw exception */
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

  /** mock a void static method to do nothing */
  @Test
  void mockVoidStaticMethodDoNothingTest() {
    try (MockedStatic<UtilForTest> mockedUtil = mockStatic(UtilForTest.class)) {
      mockedUtil.when(() -> UtilForTest.voidStaticMethod2(anyString()))
          .then(invocation -> null);
      mockedUtil.when(UtilForTest::voidStaticMethod).then(invocation -> null);

      service.feature3("");

      mockedUtil.verify(() -> UtilForTest.voidStaticMethod2(anyString()), times(1));
      mockedUtil.verify(UtilForTest::voidStaticMethod, times(1));
    }
  }

  /** mock WhenNew objects using Mockito's mockConstruction */
  @Test
  void mockWhenNewObjectTest() {
    try (MockedConstruction<Post> mockedPost = mockConstruction(Post.class)) {
      service.feature7();

      Post constructed = mockedPost.constructed().get(0);
      verify(constructed, times(1)).setBody(anyString());
    }
  }
}
