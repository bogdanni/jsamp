package org.astrogrid.samp.xmlrpc;

import java.io.IOException;
import java.net.MalformedURLException;
import java.net.URL;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.astrogrid.samp.RegInfo;
import org.astrogrid.samp.SampUtils;
import org.astrogrid.samp.client.ClientProfile;
import org.astrogrid.samp.client.HubConnection;
import org.astrogrid.samp.client.SampException;
import org.astrogrid.samp.hub.KeyGenerator;

/**
 * SampXmlRpcHandler implementation which passes Standard Profile-type XML-RPC
 * calls to a hub connection factory to provide a Standard Profile hub server.
 *
 * @author   Mark Taylor
 * @since    15 Jul 2008
 */
class HubXmlRpcHandler implements SampXmlRpcHandler {

    private static final String PREFIX = "samp.hub.";
    private final HubActor actor_;

    /**
     * Constructor.
     *
     * @param   xClientFactory  XML-RPC client factory implementation
     * @param   profile  hub connection factory
     * @param   secret  password required for client registration
     */
    public HubXmlRpcHandler( SampXmlRpcClientFactory xClientFactory,
                             ClientProfile profile, String secret,
                             KeyGenerator keyGen ) {
        actor_ = new HubActorImpl( xClientFactory, profile, secret, keyGen );
    }

    public boolean canHandleCall( String fqName ) {
        return fqName.startsWith( PREFIX );
    }

    public Object handleCall( String fqName, List params, Object reqInfo )
            throws Exception {
        if ( ! canHandleCall( fqName ) ) {
            throw new IllegalArgumentException( "No I can't" );
        }
        ActorHandler.checkSampParams( params );
        String name = fqName.substring( PREFIX.length() );
        Object result = null;
        switch ( name ) {
            case "ping":
                if ( params.isEmpty() ) {
                    actor_.ping();
                }
                else if ( params.size() == 1 ) {
                    actor_.ping( ActorHandler.checkString( fqName, params, 0 ) );
                }
                else {
                    throw ActorHandler.badArgs( fqName, params );
                }
                break;
            case "register":
                ActorHandler.checkArgCount( fqName, params, 1 );
                result = actor_.register(
                    ActorHandler.checkString( fqName, params, 0 ) );
                break;
            case "unregister":
                ActorHandler.checkArgCount( fqName, params, 1 );
                actor_.unregister(
                    ActorHandler.checkString( fqName, params, 0 ) );
                break;
            case "setXmlrpcCallback":
                ActorHandler.checkArgCount( fqName, params, 2 );
                actor_.setXmlrpcCallback(
                    ActorHandler.checkString( fqName, params, 0 ),
                    ActorHandler.checkString( fqName, params, 1 ) );
                break;
            case "declareMetadata":
                ActorHandler.checkArgCount( fqName, params, 2 );
                actor_.declareMetadata(
                    ActorHandler.checkString( fqName, params, 0 ),
                    ActorHandler.checkMap( fqName, params, 1 ) );
                break;
            case "getMetadata":
                ActorHandler.checkArgCount( fqName, params, 2 );
                result = actor_.getMetadata(
                    ActorHandler.checkString( fqName, params, 0 ),
                    ActorHandler.checkString( fqName, params, 1 ) );
                break;
            case "declareSubscriptions":
                ActorHandler.checkArgCount( fqName, params, 2 );
                actor_.declareSubscriptions(
                    ActorHandler.checkString( fqName, params, 0 ),
                    ActorHandler.checkMap( fqName, params, 1 ) );
                break;
            case "getSubscriptions":
                ActorHandler.checkArgCount( fqName, params, 2 );
                result = actor_.getSubscriptions(
                    ActorHandler.checkString( fqName, params, 0 ),
                    ActorHandler.checkString( fqName, params, 1 ) );
                break;
            case "getRegisteredClients":
                ActorHandler.checkArgCount( fqName, params, 1 );
                result = actor_.getRegisteredClients(
                    ActorHandler.checkString( fqName, params, 0 ) );
                break;
            case "getSubscribedClients":
                ActorHandler.checkArgCount( fqName, params, 2 );
                result = actor_.getSubscribedClients(
                    ActorHandler.checkString( fqName, params, 0 ),
                    ActorHandler.checkString( fqName, params, 1 ) );
                break;
            case "notify":
                ActorHandler.checkArgCount( fqName, params, 3 );
                actor_.notify(
                    ActorHandler.checkString( fqName, params, 0 ),
                    ActorHandler.checkString( fqName, params, 1 ),
                    ActorHandler.checkMap( fqName, params, 2 ) );
                break;
            case "notifyAll":
                ActorHandler.checkArgCount( fqName, params, 2 );
                result = actor_.notifyAll(
                    ActorHandler.checkString( fqName, params, 0 ),
                    ActorHandler.checkMap( fqName, params, 1 ) );
                break;
            case "call":
                ActorHandler.checkArgCount( fqName, params, 4 );
                result = actor_.call(
                    ActorHandler.checkString( fqName, params, 0 ),
                    ActorHandler.checkString( fqName, params, 1 ),
                    ActorHandler.checkString( fqName, params, 2 ),
                    ActorHandler.checkMap( fqName, params, 3 ) );
                break;
            case "callAll":
                ActorHandler.checkArgCount( fqName, params, 3 );
                result = actor_.callAll(
                    ActorHandler.checkString( fqName, params, 0 ),
                    ActorHandler.checkString( fqName, params, 1 ),
                    ActorHandler.checkMap( fqName, params, 2 ) );
                break;
            case "callAndWait":
                ActorHandler.checkArgCount( fqName, params, 4 );
                result = actor_.callAndWait(
                    ActorHandler.checkString( fqName, params, 0 ),
                    ActorHandler.checkString( fqName, params, 1 ),
                    ActorHandler.checkMap( fqName, params, 2 ),
                    ActorHandler.checkString( fqName, params, 3 ) );
                break;
            case "reply":
                ActorHandler.checkArgCount( fqName, params, 3 );
                actor_.reply(
                    ActorHandler.checkString( fqName, params, 0 ),
                    ActorHandler.checkString( fqName, params, 1 ),
                    ActorHandler.checkMap( fqName, params, 2 ) );
                break;
            default:
                throw new UnsupportedOperationException( "Unknown method "
                                                       + fqName );
        }
        return result == null ? "" : result;
    }

    /**
     * Implementation of the {@link HubActor} interface which does 
     * the work for this class.
     * Apart from a few methods which have Standard-Profile-specific
     * aspects, the work is simply delegated to the hub connection factory.
     */
    private static class HubActorImpl implements HubActor {
        private final SampXmlRpcClientFactory xClientFactory_;
        private final ClientProfile profile_;
        private final String secret_;
        private final KeyGenerator keyGen_;
        private final Map clientMap_;

        /**
         * Constructor.
         *
         * @param   xClientFactory  XML-RPC client factory implementation
         * @param   profile  hub connection factory
         * @param   secret  password required for client registration
         * @param   keyGen  generator for private keys
         */
        HubActorImpl( SampXmlRpcClientFactory xClientFactory,
                      ClientProfile profile, String secret,
                      KeyGenerator keyGen ) {
            xClientFactory_ = xClientFactory;
            profile_ = profile;
            secret_ = secret;
            keyGen_ = keyGen;
            clientMap_ = Collections.synchronizedMap( new HashMap() );
        }

        public Map register( String secret ) throws SampException {
            if ( ! profile_.isHubRunning() ) {
                throw new SampException( "Hub not running" );
            }
            else if ( secret_.equals( secret ) ) {
                HubConnection connection = profile_.register();
                if ( connection == null ) {
                    throw new SampException( "Hub is not running" );
                }
                String privateKey = keyGen_.next();
                RegInfo regInfo = connection.getRegInfo();
                regInfo.put( RegInfo.PRIVATEKEY_KEY, privateKey );
                clientMap_.put( privateKey, connection );
                return regInfo;
            }
            else {
                throw new SampException( "Bad password" );
            }
        }

        public void unregister( String privateKey ) throws SampException {
            HubConnection connection =
                (HubConnection) clientMap_.remove( privateKey );
            if ( connection == null ) {
                throw new SampException( "Unknown private key" );
            }
            else {
                connection.unregister();
            }
        }

        public void ping( String privateKey ) throws SampException {
            getConnection( privateKey ).ping();
        }

        public void setXmlrpcCallback( String privateKey, String surl )
                throws SampException {
            SampXmlRpcClient xClient;
            try {
                xClient = xClientFactory_.createClient( new URL( surl ) );
            }
            catch ( MalformedURLException e ) {
                throw new SampException( "Bad URL: " + surl, e );
            }
            catch ( IOException e ) {
                throw new SampException( "No connection: "
                                       + e.getMessage(), e );
            }
            getConnection( privateKey )
                .setCallable( new XmlRpcCallableClient( xClient, privateKey ) );
        }

        public void declareMetadata( String privateKey, Map metadata )
                throws SampException {
            getConnection( privateKey ).declareMetadata( metadata );
        }

        public Map getMetadata( String privateKey, String clientId ) 
                throws SampException {
            return getConnection( privateKey ).getMetadata( clientId );
        }

        public void declareSubscriptions( String privateKey, Map subs ) 
                throws SampException {
            getConnection( privateKey ).declareSubscriptions( subs );
        }

        public Map getSubscriptions( String privateKey, String clientId ) 
                throws SampException {
            return getConnection( privateKey ).getSubscriptions( clientId );
        }

        public List getRegisteredClients( String privateKey ) 
                throws SampException {
            return Arrays.asList( getConnection( privateKey )
                                 .getRegisteredClients() );
        }

        public Map getSubscribedClients( String privateKey, String mtype ) 
                throws SampException {
            return getConnection( privateKey ).getSubscribedClients( mtype );
        }

        public void notify( String privateKey, String recipientId, Map msg ) 
                throws SampException {
            getConnection( privateKey ).notify( recipientId, msg );
        }

        public List notifyAll( String privateKey, Map msg ) 
                throws SampException {
            return getConnection( privateKey ).notifyAll( msg );
        }

        public String call( String privateKey, String recipientId,
                            String msgTag, Map msg )
                throws SampException {
            return getConnection( privateKey ).call( recipientId, msgTag, msg );
        }

        public Map callAll( String privateKey, String msgTag, Map msg ) 
                throws SampException {
            return getConnection( privateKey ).callAll( msgTag, msg );
        }

        public Map callAndWait( String privateKey, String recipientId, Map msg,
                                String timeoutStr ) 
                throws SampException {
            int timeout;
            try {
                timeout = SampUtils.decodeInt( timeoutStr );
            }
            catch ( Exception e ) {
                throw new SampException( "Bad timeout format"
                                       + " (should be SAMP int)", e );
            }
            return getConnection( privateKey )
                  .callAndWait( recipientId, msg, timeout );
        }

        public void reply( String privateKey, String msgId, Map response ) 
                throws SampException {
            getConnection( privateKey ).reply( msgId, response );
        }

        public void ping() throws SampException {
            if ( ! profile_.isHubRunning() ) {
                throw new SampException( "Hub is stopped" );
            }
        }

        /**
         * Returns the HubConnection associated with a private key used
         * by this hub actor.
         *
         * @param  privateKey  private key
         * @return  connection for <code>privateKey</code>
         */
        private HubConnection getConnection( String privateKey )
                throws SampException {
            HubConnection connection =
                (HubConnection) clientMap_.get( privateKey );
            if ( connection == null ) {
                throw new SampException( "Unknown private key" );
            }
            else {
                return connection;
            }
        }
    }
}
