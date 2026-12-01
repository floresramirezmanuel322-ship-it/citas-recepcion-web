package pe.edu.senati.citas_recepcion_web.comun;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class HtmlTests {
	@Test
	void escapesHtmlCharactersInUntrustedText() {
		assertEquals(
			"&lt;script&gt;alert(&#39;x&#39;)&lt;/script&gt; &amp; &quot;texto&quot;",
			Html.esc("<script>alert('x')</script> & \"texto\"")
		);
	}
}
