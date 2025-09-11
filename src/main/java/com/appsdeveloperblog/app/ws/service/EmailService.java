package com.appsdeveloperblog.app.ws.service;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Map;

import com.appsdeveloperblog.app.ws.ui.model.request.MailRequest;
import com.appsdeveloperblog.app.ws.ui.model.response.MailResponse;
import freemarker.template.Configuration;
import freemarker.template.Template;
import freemarker.template.TemplateException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ClassPathResource;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.springframework.ui.freemarker.FreeMarkerTemplateUtils;

import javax.mail.MessagingException;
import javax.mail.internet.MimeMessage;

/**
 * Service to send emails using Spring's JavaMailSender and Freemarker templates
 */
@Service
public class EmailService {

	@Autowired
	private JavaMailSender sender; // Spring's email sender

	@Autowired
	private Configuration config; // Freemarker configuration for templates

	/**
	 * Sends an email with dynamic content generated from a Freemarker template
	 *
	 * @param request MailRequest object containing sender, recipient, subject info
	 * @param model Map containing dynamic data to populate the template
	 * @param t Freemarker template to process
	 * @return MailResponse object indicating success or failure
	 */
	public MailResponse sendEmail(MailRequest request, Map<String, Object> model, Template t) {
		MailResponse response = new MailResponse();
		MimeMessage message = sender.createMimeMessage();

		try {
			// Configure message helper for multipart emails (supports attachments)
			MimeMessageHelper helper = new MimeMessageHelper(
					message,
					MimeMessageHelper.MULTIPART_MODE_MIXED_RELATED,
					StandardCharsets.UTF_8.name()
			);

			// Add attachment (logo.png from classpath)
			helper.addAttachment("logo.png", new ClassPathResource("logo.png"));

			// Generate HTML content from Freemarker template
			String html = FreeMarkerTemplateUtils.processTemplateIntoString(t, model);

			// Set email details
			helper.setTo(request.getTo());
			helper.setText(html, true); // true = HTML content
			helper.setSubject(request.getSubject());
			helper.setFrom(request.getFrom());

			// Send the email
			sender.send(message);

			// Set success response
			response.setMessage("Mail sent to: " + request.getTo());
			response.setStatus(Boolean.TRUE);

		} catch (MessagingException | IOException | TemplateException e) {
			// Handle failure
			response.setMessage("Mail sending failure: " + e.getMessage());
			response.setStatus(Boolean.FALSE);
		}

		return response;
	}
}
