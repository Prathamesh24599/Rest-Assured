package api.listeners;

import api.retry.InfrastructureRetryAnalyzer;
import org.testng.IAnnotationTransformer;
import org.testng.annotations.ITestAnnotation;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;

/**
 * TestNG annotation transformer that automatically attaches
 * {@link InfrastructureRetryAnalyzer} to every {@code @Test} method that
 * does not already declare its own retry analyzer.
 *
 * <p>This guarantees infra-only retry behavior applies framework-wide by
 * default, without requiring every test author to manually add
 * {@code retryAnalyzer = InfrastructureRetryAnalyzer.class} to each
 * {@code @Test} annotation. Registered via {@code ApiSuiteListener} /
 * suite XML {@code <listeners>} configuration.</p>
 */
public class RetryAnnotationTransformer implements IAnnotationTransformer {

    /**
     * {@code Class} and {@code Constructor} are intentionally raw here to
     * exactly match the raw-typed signature declared by TestNG's
     * {@link IAnnotationTransformer} interface. Parameterizing these
     * (e.g. {@code Class<?>}) breaks {@code @Override} resolution against
     * the raw supertype method, so the resulting "raw type" warning is
     * suppressed rather than worked around.
     */
    @Override
    @SuppressWarnings("rawtypes")
    public void transform(ITestAnnotation annotation,
                          Class testClass,
                          Constructor testConstructor,
                          Method testMethod) {
        if (annotation.getRetryAnalyzerClass() == null) {
            annotation.setRetryAnalyzer(InfrastructureRetryAnalyzer.class);
        }
    }
}