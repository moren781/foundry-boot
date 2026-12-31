package com.foundry.common.json;

import static org.junit.jupiter.api.Assertions.assertTrue;
import java.util.Date;
import org.junit.jupiter.api.Test;

class FoundryJsonMapperTest
{
    @Test
    void dateFormatMatchesApplicationConfig() throws Exception
    {
        String json = JSON.marshal(new Date(0L));
        assertTrue(json.contains("1970-01-01 08:00:00"), json);
    }
}
