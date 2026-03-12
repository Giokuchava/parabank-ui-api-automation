package base;

import utils.ConfigReader;

/**
 * Base class for all API tests.
 * Provides shared configuration and credential constants.
 */
public class BaseApiTest {

    protected static final ConfigReader CONFIG = ConfigReader.getInstance();

    protected static final String USERNAME = CONFIG.getDefaultUsername();
    protected static final String PASSWORD = CONFIG.getDefaultPassword();

    protected static final int DEFAULT_CUSTOMER_ID = 12212;
    protected static final int DEFAULT_ACCOUNT_ID  = 12345;
}