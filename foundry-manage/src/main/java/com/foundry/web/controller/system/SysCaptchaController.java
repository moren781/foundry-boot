package com.foundry.web.controller.system;

import lombok.extern.slf4j.Slf4j;
import java.awt.image.BufferedImage;
import java.io.IOException;
import jakarta.annotation.Resource;
import javax.imageio.ImageIO;
import jakarta.servlet.ServletOutputStream;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.ModelAndView;
import com.google.code.kaptcha.Constants;
import com.google.code.kaptcha.Producer;
import com.foundry.common.core.controller.BaseController;

/**
 * 图片验证码（支持算术形式）
 * 
 * @author itorac
 */
@Slf4j
@Controller
@RequestMapping("/manage/captcha")
public class SysCaptchaController extends BaseController
{
    @Resource(name = "captchaProducer")
    private Producer captchaProducer;

    @Resource(name = "captchaProducerMath")
    private Producer captchaProducerMath;

    /**
     * 启动阶段预热 AWT 字体与 ImageIO JPEG 编码器，避免用户首次打开登录页时验证码生成阻塞 1 秒以上。
     * 在应用就绪事件中同步执行一次（约 1 秒），确保服务对外可用时首张验证码即可快速返回。
     */
    @EventListener(ApplicationReadyEvent.class)
    public void warmUp()
    {
        try
        {
            long start = System.currentTimeMillis();
            BufferedImage image = captchaProducerMath.createImage("1+1");
            ImageIO.write(image, "jpg", new java.io.ByteArrayOutputStream());
            log.debug("验证码 AWT/ImageIO 预热完成，耗时 {} ms", System.currentTimeMillis() - start);
        }
        catch (Exception e)
        {
            log.debug("验证码预热跳过：{}", e.getMessage());
        }
    }

    /**
     * 验证码生成
      *
      * <p>请求方式：HTTP</p>
      * @param request 请求参数
      * @param response 请求参数
      * @return ModelAndView
     */
    @GetMapping(value = "/captchaImage")
    public ModelAndView getKaptchaImage(HttpServletRequest request, HttpServletResponse response)
    {
        ServletOutputStream out = null;
        try
        {
            HttpSession session = request.getSession();
            response.setDateHeader("Expires", 0);
            response.setHeader("Cache-Control", "no-store, no-cache, must-revalidate");
            response.addHeader("Cache-Control", "post-check=0, pre-check=0");
            response.setHeader("Pragma", "no-cache");
            response.setContentType("image/jpeg");

            String type = request.getParameter("type");
            String capStr = null;
            String code = null;
            BufferedImage bi = null;
            if ("math".equals(type))
            {
                String capText = captchaProducerMath.createText();
                capStr = capText.substring(0, capText.lastIndexOf("@"));
                code = capText.substring(capText.lastIndexOf("@") + 1);
                bi = captchaProducerMath.createImage(capStr);
            }
            else if ("char".equals(type))
            {
                capStr = code = captchaProducer.createText();
                bi = captchaProducer.createImage(capStr);
            }
            session.setAttribute(Constants.KAPTCHA_SESSION_KEY, code);
            out = response.getOutputStream();
            ImageIO.write(bi, "jpg", out);
            out.flush();

        }
        catch (Exception e)
        {
            log.error("生成验证码异常", e);
        }
        finally
        {
            try
            {
                if (out != null)
                {
                    out.close();
                }
            }
            catch (IOException e)
            {
                log.error("关闭验证码输出流异常", e);
            }
        }
        return null;
    }
}