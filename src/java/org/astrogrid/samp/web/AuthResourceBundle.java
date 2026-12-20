package org.astrogrid.samp.web;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.Collection;
import java.util.Enumeration;
import java.util.HashSet;
import java.util.Hashtable;
import java.util.Locale;
import java.util.MissingResourceException;
import java.util.ResourceBundle;
import java.util.logging.Logger;

/**
 * ResourceBundle for internationalising the Web Profile authorization
 * dialogue.
 *
 * @author   Mark Taylor
 * @since    15 Jul 2011
 */
public class AuthResourceBundle extends ResourceBundle {

    private static final String[] CONTENT_KEYS = new String[] {
        "windowTitle",
        "appIntroductionLines",
        "nameWord",
        "originWord",
        "undeclaredWord",
        "privilegeWarningLines",
        "adviceLines",
        "questionLine",
        "yesWord",
        "noWord",
    };

    final Content content_;
    private final Hashtable map_;
    private static final Logger logger_ =
        Logger.getLogger( AuthResourceBundle.class.getName() );

    /**
     * Constructs default (English) instance.
     */
    public AuthResourceBundle() {
        this( getDefaultContent() );
    }

    /**
     * Constructs a bundle based on a Content implementation.
     *
     * @param  content  contains information required for bundle
     */
    protected AuthResourceBundle( Content content ) {
        content_ = content;
        map_ = new Hashtable();
        putEntry( "windowTitle", content.windowTitle() );
        putEntry( "appIntroductionLines", content.appIntroductionLines() );
        putEntry( "nameWord", content.nameWord() );
        putEntry( "originWord", content.originWord() );
        putEntry( "undeclaredWord", content.undeclaredWord() );
        putEntry( "privilegeWarningLines", content.privilegeWarningLines() );
        putEntry( "adviceLines", content.adviceLines() );
        putEntry( "questionLine", content.questionLine() );
        putEntry( "yesWord", content.yesWord() );
        putEntry( "noWord", content.noWord() );
        checkHasAllKeys( this );
    }

    private void putEntry( String key, String value ) {
        if ( value != null ) {
            map_.put( key, value );
        }
    }

    protected final Object handleGetObject( String key ) {
        return map_.get( key );
    }

    public final Enumeration getKeys() {
        return map_.keys();
    }

    /**
     * Returns built-in localized authorization content for the default locale
     * without reflective ResourceBundle lookup.
     *
     * @return  localized content, falling back to English
     */
    public static Content getAuthContent() {
        return getAuthContent( Locale.getDefault() );
    }

    /**
     * Returns built-in localized authorization content for a given locale
     * without reflective ResourceBundle lookup.
     *
     * @param  locale  target locale, or null for English
     * @return  localized content, falling back to English
     */
    public static Content getAuthContent( Locale locale ) {
        String lang = locale == null ? "" : locale.getLanguage();
        if ( "de".equals( lang ) ) {
            return new AuthResourceBundle_de().content_;
        }
        else if ( "fr".equals( lang ) ) {
            return new AuthResourceBundle_fr().content_;
        }
        else if ( "it".equals( lang ) ) {
            return new AuthResourceBundle_it().content_;
        }
        else {
            return getDefaultContent();
        }
    }

    /**
     * Returns a Content object based on a bundle which has the keys
     * that AuthResourceBundle is supposed to have.
     * If any of the required keys are missing, the result falls back
     * to a default bundle.
     *
     * @param  bundle  resource bundle
     * @return  content object guaranteed to have non-null contents for
     *          all its attributes
     */
    public static Content getAuthContent( final ResourceBundle bundle ) {
        if ( bundle instanceof AuthResourceBundle ) {
            return ((AuthResourceBundle) bundle).content_;
        }
        try {
            checkHasAllKeys( bundle );
        }
        catch ( MissingResourceException e ) {
            logger_.warning( "Some keys missing from localised auth resource "
                           + "bundle; using English" );
            return getDefaultContent();
        }
        return new Content() {
            public String windowTitle() {
                return bundle.getString( "windowTitle" );
            }
            public String appIntroductionLines() {
                return bundle.getString( "appIntroductionLines" );
            }
            public String nameWord() {
                return bundle.getString( "nameWord" );
            }
            public String originWord() {
                return bundle.getString( "originWord" );
            }
            public String undeclaredWord() {
                return bundle.getString( "undeclaredWord" );
            }
            public String privilegeWarningLines() {
                return bundle.getString( "privilegeWarningLines" );
            }
            public String adviceLines() {
                return bundle.getString( "adviceLines" );
            }
            public String questionLine() {
                return bundle.getString( "questionLine" );
            }
            public String yesWord() {
                return bundle.getString( "yesWord" );
            }
            public String noWord() {
                return bundle.getString( "noWord" );
            }
        };
    }

    /**
     * Returns all the methods of the Content interface which correspond
     * to AuthResourceBundle entries.
     *
     * @return  resource bundle methods, all have no arguments and return String
     */
    static Method[] getContentMethods() {
        return Content.class.getMethods();
    }

    /**
     * Determines if a bundle has all the required keys for this class.
     *
     * @param  bundle  bundle to test
     * @return   true iff bundle has all required keys
     */
    static void checkHasAllKeys( ResourceBundle bundle ) {
        Collection bkeys = new HashSet();
        for ( Enumeration en = bundle.getKeys(); en.hasMoreElements(); ) {
            bkeys.add( en.nextElement() );
        }
        Collection mnames = new HashSet( Arrays.asList( CONTENT_KEYS ) );
        mnames.removeAll( bkeys );
        if ( ! mnames.isEmpty() ) {
            throw new MissingResourceException(
                          "Missing resources " + mnames,
                          AuthResourceBundle.class.getName(),
                          mnames.iterator().next().toString() );
        }
    }

    /**
     * Returns a default Content implementation.
     *
     * @return  english content
     */
    private static Content getDefaultContent() {
        return new AuthResourceBundle_en.EnglishContent();
    }

    /**
     * Returns a string suitable for entry into a .properties file
     * for a given Method of a given Content object.
     *
     * @param  content  auth resource content
     * @param  method   Content method (public String x())
     */
    private static String toPropertyString( Content content, Method method ) {
        try {
            String value = (String) method.invoke( content, new Object[ 0 ] );
            value = value.replaceAll( "\n", "\\\\n" );
            StringBuffer sbuf = new StringBuffer();
            sbuf.append( method.getName() )
                .append( '=' );
            for ( int i = 0; i < value.length(); i++ ) {
                char c = value.charAt( i );
                if ( c == '\n' ) {
                    sbuf.append( "\\n" );
                }
                else if ( c >= 32 && c < 128 ) {
                    sbuf.append( c );
                }
                else {
                    String xs = Integer.toHexString( (int) c );
                    sbuf.append( "\\u" );
                    for ( int j = xs.length(); j < 4; j++ ) {
                        sbuf.append( '0' );
                    }
                    sbuf.append( xs );
                }
            }
            return sbuf.toString();
        }
        catch ( IllegalAccessException e ) {
            throw (RuntimeException)
                  new RuntimeException( "Failed to call method "
                                      + method.getName() )
                .initCause( e );
        }
        catch ( InvocationTargetException e ) {
            throw (RuntimeException)
                  new RuntimeException( "Failed to call method "
                                      + method.getName() )
                .initCause( e );
        }
    }

    /**
     * Writes a template .properties file.  Sensitive to the locale.
     */
    public static void main( String[] args ) {
        ResourceBundle lBundle =
            ResourceBundle.getBundle( AuthResourceBundle.class.getName() );
        Content lContent = getAuthContent( lBundle );
        Content dContent = getDefaultContent();
        Method[] methods = getContentMethods();
        System.out.println( "# Template for "
                          + AuthResourceBundle.class.getName()
                          + "_xx.properties file," );
        System.out.println( "# giving localised text "
                          + "for Web Profile client authorization dialogue." );
        System.out.println( "# Please fill in language-specific values for "
                          + "each key, as in the example." );
        System.out.println( "# Follow the capitalization and punctuation "
                          + "of the English version." );
        System.out.println( "# Long lines should be broken up with return "
                          + "characters (\\n)." );
        System.out.println( "# Encoding is ISO 8859-1; "
                          + "see java.util.Properties docs for detailed "
                          + "syntax." );
        System.out.println( "#" );
        System.out.println( "# Alternatively, implement "
                          + AuthResourceBundle.class.getName() + "_xx" );
        System.out.println( "# using " + AuthResourceBundle_en.class.getName()
                          + " as an example." );
        System.out.println();
        for ( int im = 0; im < methods.length; im++ ) {
            Method method = methods[ im ];
            System.out.println( "# " + toPropertyString( dContent, method ) );
            System.out.println( toPropertyString( lContent, method ) );
        }
    }

    /**
     * Defines the keys and value types required for a bundle of this class.
     * See the English language implementation in
     * {@link AuthResourceBundle_en} for example text.
     *
     * <p>All methods have no arguments and return a String.
     * The methods with names
     * that end "<code>Lines</code>" should return text which contains
     * line breaks (<code>\n</code> characters).  Each such line will
     * be displayed as it stands in the GUI, so it shouldn't be too long.
     *
     * <p>The method names define the keys which can be used if a
     * property resource file is used to supply the content.
     */
    public static interface Content {

        /**
         * Returns the title for the confirmation window.
         */
        String windowTitle();

        /**
         * Returns lines introducing the registration request.
         */
        String appIntroductionLines();

        /**
         * Returns the word meaning "Name" (initial capitalised).
         */
        String nameWord();

        /**
         * Returns the word meaning "Origin" (initial capitalised).
         */
        String originWord();

        /**
         * Returns the word meaning "undeclared" (not capitalised).
         */
        String undeclaredWord();

        /**
         * Returns lines suitable explaining the privileges that a
         * registered client will have.
         */
        String privilegeWarningLines();

        /**
         * Returns lines with advice on whether you should accept or decline.
         */
        String adviceLines();

        /**
         * Returns a line asking whether to authorize (yes/no).
         */
        String questionLine();

        /**
         * Returns the word meaning "Yes" (initial capitalised).
         */
        String yesWord();

        /**
         * Returns the word meaning "No" (initial capitalised).
         */
        String noWord();
    }
}
