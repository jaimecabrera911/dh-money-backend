package com.dhmoney;

import org.junit.platform.suite.api.SelectPackages;
import org.junit.platform.suite.api.Suite;
import org.junit.platform.suite.api.SuiteDisplayName;

@Suite
@SuiteDisplayName("All Unit Tests Suite")
@SelectPackages({"com.dhmoney.service", "com.dhmoney.controller"})
public class AllUnitTestSuite {
    // This class remains empty, it is used only as a holder for the above annotations
}