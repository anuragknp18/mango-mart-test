package com.mangomart.tests;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.testng.annotations.Test;

public class TestClass {
	@Test
	public void testtheTest() {
		WebDriver driver = new ChromeDriver();
		driver.get("https://www.facebook.com");
	}

}
