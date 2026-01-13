package in.codifi.reports.loader;

import javax.enterprise.context.ApplicationScoped;
import javax.enterprise.event.Observes;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;

import io.quarkus.runtime.StartupEvent;

@SuppressWarnings("serial")
@ApplicationScoped
public class InitialLoader extends HttpServlet {

	public void init(@Observes StartupEvent ev) throws ServletException {
//		HazelcastConfig.getInstance().getLoggingSwitch().put(AppConstants.MODULE_REPORTS, true);
	}

}
