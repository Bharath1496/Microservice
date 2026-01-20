package com.dyashin.tokengenerator.dto;

import java.time.LocalDateTime;


import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;


@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter

public class OTPEntry {
	

	private Integer OTP;
	private LocalDateTime expiry;
	

	public Integer getOTP() {
		return OTP;
	}
	public void setOTP(Integer oTP) {
		OTP = oTP;
	}
	public LocalDateTime getTime() {
		return expiry;
	}
	public void setTime(LocalDateTime time) {
		this.expiry = time;
	}
	

}
