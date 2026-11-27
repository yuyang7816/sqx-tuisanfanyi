package com.maxd.modules.captcha.service;

import java.awt.image.BufferedImage;

public interface SysCaptchaService {

    BufferedImage getCaptcha(String uuid);

    boolean validate(String uuid, String code);


}
