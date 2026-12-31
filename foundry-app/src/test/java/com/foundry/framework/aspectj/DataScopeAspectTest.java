package com.foundry.framework.aspectj;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import java.lang.reflect.Method;
import org.junit.jupiter.api.Test;
import com.foundry.common.exception.ServiceException;
import com.foundry.framework.aspectj.DataScopeAspect;

class DataScopeAspectTest
{
    @Test
    void identifierWhitelist() throws Exception
    {
        Method method = DataScopeAspect.class.getDeclaredMethod("validateIdentifier", String.class, String.class);
        method.setAccessible(true);
        assertDoesNotThrow(() -> {
            try
            {
                method.invoke(null, "d", "deptAlias");
                method.invoke(null, "", "userAlias");
            }
            catch (Exception e)
            {
                throw new RuntimeException(e);
            }
        });
        assertThrows(ServiceException.class, () -> {
            try
            {
                method.invoke(null, "d; drop table sys_user", "deptAlias");
            }
            catch (java.lang.reflect.InvocationTargetException e)
            {
                throw (ServiceException) e.getCause();
            }
        });
    }
}
