/**
 * 
 */
package fr.n7.stl.minic.ast.expression.accessible;

import fr.n7.stl.minic.ast.SemanticsUndefinedException;
import fr.n7.stl.minic.ast.expression.AbstractField;
import fr.n7.stl.minic.ast.expression.Expression;
import fr.n7.stl.tam.ast.Fragment;
import fr.n7.stl.tam.ast.TAMFactory;
import fr.n7.stl.tam.ast.Register;
import fr.n7.stl.minic.ast.instruction.declaration.VariableDeclaration;
import fr.n7.stl.minic.ast.expression.accessible.VariableAccess;
import fr.n7.stl.minic.ast.expression.accessible.IdentifierAccess;

/**
 * Implementation of the Abstract Syntax Tree node for accessing a field in a record.
 * @author Marc Pantel
 *
 */
public class FieldAccess extends AbstractField<AccessibleExpression> implements AccessibleExpression {

	/**
	 * Construction for the implementation of a record field access expression Abstract Syntax Tree node.
	 * @param _record Abstract Syntax Tree for the record part in a record field access expression.
	 * @param _name Name of the field in the record field access expression.
	 */
	public FieldAccess(AccessibleExpression _record, String _name) {
		super(_record, _name);
	}

	/**
	 * Provides access to the record expression.
	 * @return Expression that evaluates as the record.
	 */
	public Expression getRecord() {
		return this.record;
	}

	/* (non-Javadoc)
	 * @see fr.n7.stl.block.ast.Expression#getCode(fr.n7.stl.tam.ast.TAMFactory)
	 */
	@Override
	public Fragment getCode(TAMFactory _factory) {
		Fragment frag =_factory.createFragment();
		Expression exp = this.record;
		int off = this.field.getOffset();
		while (exp instanceof FieldAccess) {
			exp = ((FieldAccess) exp).getRecord();
		}
		VariableAccess va = (VariableAccess) ((IdentifierAccess) exp).getExpression();
		VariableDeclaration vd = (VariableDeclaration) va.getDeclaration();
		frag.add(_factory.createLoad(vd.getRegister(), vd.getOffset()+off, this.field.getType().length()));
		return frag;
	}

}
